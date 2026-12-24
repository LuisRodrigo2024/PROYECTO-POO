package pe.edu.uni.ProyectoColegio.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.exception.ResourceNotFoundException;
import pe.edu.uni.ProyectoColegio.repository.HorarioRepository;

@Service
@RequiredArgsConstructor
public class HorarioService {

    private final HorarioRepository horarioRepository;

    public List<Map<String, Object>> horario_Seccion(int codigoSeccion) {
        if (!horarioRepository.existsSeccion(codigoSeccion)) {
            throw new ResourceNotFoundException("La sección no existe.");
        }
        return horarioRepository.findHorarioBySeccion(codigoSeccion);
    }

    public List<Map<String, Object>> horario_Profesor(int codigoProfesor) {
        if (!horarioRepository.existsProfesor(codigoProfesor)) {
            throw new ResourceNotFoundException("El profesor no existe.");
        }
        return horarioRepository.findHorarioByProfesor(codigoProfesor);
    }
}
