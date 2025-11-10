package com.kauan.paiva.clean_arch.infra.persistence;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Mapping;
import org.springframework.data.elasticsearch.annotations.Setting;

import java.time.LocalDate;

@Document(indexName = "usuario_teste")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Setting(settingPath = "/settings/setting.json")
@Mapping(mappingPath = "/mappings/documentoDocument.json")
public class UsuarioDocument {

    @Id
    private Long id;
    private String cpf;
    private String nome;
    private LocalDate nascimento;
    private String email;
}