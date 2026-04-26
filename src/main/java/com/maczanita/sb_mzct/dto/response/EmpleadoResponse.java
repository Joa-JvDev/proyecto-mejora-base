package com.maczanita.sb_mzct.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmpleadoResponse {

    private Long id;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String dni;
    private String cargo;

}
