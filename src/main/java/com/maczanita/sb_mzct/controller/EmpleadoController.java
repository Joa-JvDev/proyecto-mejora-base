package com.maczanita.sb_mzct.controller;

import com.maczanita.sb_mzct.dto.response.DniResponse;
import com.maczanita.sb_mzct.service.EmpleadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/empleado")
@RequiredArgsConstructor
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    @GetMapping("/buscar-data")
    public ResponseEntity<DniResponse> findDataByDni(@RequestParam String dni) {
        return ResponseEntity.ok(empleadoService.findByDni(dni));
    }

}
