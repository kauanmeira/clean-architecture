package com.kauan.paiva.clean_arch.infra.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UsuarioDocumentRepository extends AbstractElasticSearchRepository<UsuarioDocument, Long> {

    @Autowired
    protected UsuarioDocumentRepository(ObjectMapper customObjectMapper,
                                        ElasticSearchConnection elasticSearchConnection) {
        super(customObjectMapper, tenantResolver, elasticSearchConnection);
    }


    @Override
    protected void atribuirHighLight(DocumentoDocument entity, List<String> highlight) {
        entity.setHighlights(highlight);
    }
}
