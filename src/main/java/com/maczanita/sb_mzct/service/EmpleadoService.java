package com.maczanita.sb_mzct.service;

import com.maczanita.sb_mzct.dto.request.EmpleadoRequest;
import com.maczanita.sb_mzct.dto.response.DniResponse;
import com.maczanita.sb_mzct.dto.response.EmpleadoResponse;

public interface EmpleadoService {

    DniResponse findByDni(String dni);
    EmpleadoResponse create(EmpleadoRequest request);


}
