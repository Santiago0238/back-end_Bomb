package com.taller.proye01.servicioIMP;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taller.proye01.model.Modulo;
import com.taller.proye01.repository.ModuloRepo;
import com.taller.proye01.servicio.ModuloService;

@Service
public class ModuloServiceIMP implements ModuloService {

    private final ModuloRepo moduloRepo;

    public ModuloServiceIMP(ModuloRepo moduloRepo) {
        this.moduloRepo = moduloRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listar() {
        return moduloRepo.findAllByOrderByNombreAsc()
                .stream()
                .map(this::convertirARespuesta)
                .toList();
    }

    private Map<String, Object> convertirARespuesta(Modulo modulo) {
        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("id", modulo.getId());
        respuesta.put("codigo", modulo.getCodigo());
        respuesta.put("nombre", modulo.getNombre());

        return respuesta;
    }
}