package pe.edu.uni.ProyectoColegio.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pe.edu.uni.ProyectoColegio.config.JwtProperties;
import pe.edu.uni.ProyectoColegio.config.SecurityConfig;
import pe.edu.uni.ProyectoColegio.exception.GlobalExceptionHandler;
import pe.edu.uni.ProyectoColegio.security.JwtAuthenticationFilter;
import pe.edu.uni.ProyectoColegio.security.JwtService;
import pe.edu.uni.ProyectoColegio.security.RestAccessDeniedHandler;
import pe.edu.uni.ProyectoColegio.security.RestAuthenticationEntryPoint;
import pe.edu.uni.ProyectoColegio.security.UserPrincipal;
import pe.edu.uni.ProyectoColegio.service.ConsultasService;
import pe.edu.uni.ProyectoColegio.service.LoginService;
import pe.edu.uni.ProyectoColegio.service.MatriculaService;
import pe.edu.uni.ProyectoColegio.service.RecuperarContrasenaService;

@WebMvcTest(controllers = { AuthController.class, HealthController.class, MatriculaController.class })
@Import({
        SecurityConfig.class,
        GlobalExceptionHandler.class,
        JwtProperties.class,
        JwtService.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class
})
class AuthControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private LoginService loginService;

    @MockBean
    private RecuperarContrasenaService recuperarContrasenaService;

    @MockBean
    private MatriculaService matriculaService;

    @MockBean
    private ConsultasService consultasService;

    @Test
    void healthEndpoint_isPublicAndReturnsUp() throws Exception {
        mockMvc.perform(get("/api/colegio/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void login_withBlankBody_returnsStructuredValidationError() throws Exception {
        mockMvc.perform(post("/api/colegio/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"\",\"clave\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.usuario").exists());
    }

    @Test
    void matricula_withoutToken_returns401Json() throws Exception {
        mockMvc.perform(post("/api/colegio/matricula")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void matricula_withProfesorRole_returns403Json() throws Exception {
        String profToken = jwtService.generateToken(
                new UserPrincipal(1, "aramirez", "ALBERTO", "RAMIREZ", 2, "PROFESOR"));

        mockMvc.perform(post("/api/colegio/matricula")
                        .header("Authorization", "Bearer " + profToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alu_id\":4,\"sec_id\":13,\"mat_tipo\":\"REGULAR\",\"mat_fecha\":\"15/01/2025\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
