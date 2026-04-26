package com.maczanita.sb_mzct.service.impl;

import com.maczanita.sb_mzct.client.DniApiClient;
import com.maczanita.sb_mzct.dto.request.EmpleadoRequest;
import com.maczanita.sb_mzct.dto.response.DniResponse;
import com.maczanita.sb_mzct.dto.response.EmpleadoResponse;
import com.maczanita.sb_mzct.repository.EmpleadoRepository;
import com.maczanita.sb_mzct.service.EmpleadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmpleadoServiceImpl implements EmpleadoService {

    private final DniApiClient dniApiClient;
    private final EmpleadoRepository empleadoRepository;

    @Override
    public DniResponse findByDni(String dni) {

        if (empleadoRepository.existsByDni(dni)) {
            throw new RuntimeException("El dni " + dni + " ya existe");
        }

        DniResponse searchResult = dniApiClient.consultar(dni);

        if (searchResult == null) {
            throw new RuntimeException("El dni " + dni + " no existe");
        }
        return searchResult;
    }

    @Override
    public EmpleadoResponse create(EmpleadoRequest request) {
        return null;
    }
}
