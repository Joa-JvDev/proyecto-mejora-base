package com.maczanita.sb_mzct.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
public class DniResponse {
    private String first_name;
    private String first_last_name;
    private String second_last_name;
    private String full_name;
    private String document_number;
}
