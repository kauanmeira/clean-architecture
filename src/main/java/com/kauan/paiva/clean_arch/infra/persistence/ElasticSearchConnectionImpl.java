package com.kauan.paiva.clean_arch.infra.persistence;


import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch.core.DeleteRequest;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.json.JsonData;
import lombok.extern.slf4j.Slf4j;


import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@SuppressWarnings("deprecation")
@Slf4j
@Component
@ConditionalOnMissingBean(ElasticSearchConnectionMock.class)
public class ElasticSearchConnectionImpl implements ElasticSearchConnection {

    private static final Pattern EXPRESSAO_HIGHLIGHT_EXTRACAO_SELETOR = Pattern.compile("\"highlight\"\\s{0,600}:\\s{0,600}\\{\\s{0,600}\"([^\"]+)\"\\s{0,600}:");

    private final ElasticsearchClient elasticsearchClient;
    private final RestHighLevelClient restHighLevelClient;
    private final ElasticsearchHighlightService elasticsearchHighlightService;
    private final SortStrategyService sortStrategyService;

    public ElasticSearchConnectionImpl(ElasticsearchHighlightService elasticsearchHighlightService,
                                       RestHighLevelClient restHighLevelClient,
                                       ElasticsearchClient elasticsearchClient,
                                       SortStrategyService sortStrategyService) {
        this.elasticsearchHighlightService = elasticsearchHighlightService;
        this.restHighLevelClient = restHighLevelClient;
        this.elasticsearchClient = elasticsearchClient;
        this.sortStrategyService = sortStrategyService;
    }

    @Override
    public void delete(String indice, String id) {
        DeleteRequest deleteRequest = new DeleteRequest.Builder()
                .index(indice)
                .id(id)
                .refresh(Refresh.WaitFor)
                .build();

        try {
            elasticsearchClient.delete(deleteRequest);
        } catch (Exception e) {
            log.error("delete - Erro ao excluir registro {}", e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    @Override
    public List<String> searchIdsBySpecification(SearchParams searchParams) {
        SearchResponse searchResponse = search(searchParams);
        return Arrays.stream(getHits(searchResponse)).map(SearchHit::getId).toList();
    }

    //Necessario a consulta por specification para não gerar erro 404 no dynatrace.
    @Override
    public boolean existsById(SearchParams searchParams) {
        String specification = "id==".concat(searchParams.getId());
        searchParams = searchParams.builder().comSpecification(specification).comPaginacao(PageRequest.of(0, 1)).build();
        return !searchIdsBySpecification(searchParams).isEmpty();
    }

    @Override
    public Registro searchById(SearchParams searchParams) {
        GetRequest getRequest = new GetRequest(searchParams.getIndice(), searchParams.getId());

        if (searchParams.existemCamposStored()) {
            getRequest.fetchSourceContext(new FetchSourceContext(true, searchParams.getCamposStored(), null));
            getRequest.storedFields(searchParams.getCamposStored());
        }

        GetResponse getResponse = this.getResponse(getRequest);
        return isNull(getResponse.getSourceAsString()) ? null : toRegistro(getResponse);
    }

    private Registro toRegistro(GetResponse getResponse) {
        return Registro.builder()
                .id(getResponse.getId())
                .indice(getResponse.getIndex())
                .json(getResponse.getSourceAsString())
                .seqNo(getResponse.getSeqNo())
                .primaryTerm(getResponse.getPrimaryTerm())
                .fields(getResponse.getFields())
                .build();
    }

    @Override
    public ListaRegistros searchParams(SearchParams searchParams) {
        SearchResponse searchResponse = search(searchParams);
        return ListaRegistros.builder().quantidadeTotal(Objects.requireNonNull(searchResponse.getHits().getTotalHits()).value)
                .listaDeRegistros(Arrays.stream(getHits(searchResponse))
                        .map(s -> toRegistro(s, searchParams.existemCamposInnerHits())).toList()).build();
    }

    private Registro toRegistro(SearchHit hit, boolean isRetornoInnerHits) {
        String seletor = elasticsearchHighlightService.getSeletor(hit.toString(), EXPRESSAO_HIGHLIGHT_EXTRACAO_SELETOR);
        HighlightField highlightField = hit.getHighlightFields().get(seletor);

        var json = isRetornoInnerHits ? hit.toString() : hit.getSourceAsString();

        return Registro.builder()
                .id(hit.getId())
                .json(json)
                .highlights(elasticsearchHighlightService.cleanHighLight(highlightField))
                .seqNo(hit.getSeqNo())
                .primaryTerm(hit.getPrimaryTerm())
                .fields(hit.getFields())
                .build();
    }

    private Registro toRegistro(IndexResponse request) {
        return Registro.builder().id(request.id()).indice(request.index()).seqNo(request.seqNo()).primaryTerm(request.primaryTerm()).build();
    }

    @Override
    public long searchCount(SearchParams searchParams) {
        return searchCount(searchParams.getIndice(), searchParams.getSpecification(), PageRequest.of(0, 1), searchParams.getCampoFatorRanqueamento())
                .getCount();
    }

    @Override
    public Registro save(Registro registro, boolean validarVersion, boolean esperarAtualizar) {
        log.debug("insert - Inserindo registro no indice {} com id {}", registro.getIndice(), registro.getId());
        log.trace("insert - json {}", registro.getJson());
        IndexRequest.Builder<JsonData> request = new IndexRequest.Builder<>();
        request.index(registro.getIndice()).id(registro.getId());

        if (esperarAtualizar) {
            request.refresh(Refresh.WaitFor);
        }
        try {
            createPipeline(request, registro.getPipeline());
            request.document(JsonData.fromJson(registro.getJson()));
            if (validarVersion && nonNull(registro.getSeqNo())) {
                request.ifSeqNo(registro.getSeqNo());
                request.ifPrimaryTerm(registro.getPrimaryTerm());
            }
            log.debug("Salvando registro: {}", registro.getId());
            return toRegistro(elasticsearchClient.index(request.build()));
        } catch (IOException e) {
            log.error("insert - Erro ao inserir registro no índice {} com id {}. Detalhes da exceção:", registro.getIndice(), registro.getId(), e);
            throw new IllegalArgumentException(e);
        } catch (ElasticsearchException e) {
            log.error("insert - Erro ao inserir registro no índice {} com id {}. Detalhes da exceção:", registro.getIndice(), registro.getId(), e);
            if (Objects.equals(RestStatus.CONFLICT, e.status())) {
                throw new VersionConflictEngineException(e.getShardId(), e.getMessage(), e);
            }
            throw e;
        }
    }

    private void createPipeline(IndexRequest.Builder<JsonData> requestBuilder, String nomePipeline) throws IOException {
        if (nonNull(nomePipeline) && !nomePipeline.isEmpty()) {
            elasticsearchClient.ingest().putPipeline(elasticsearchHighlightService.createRequestPipeline(nomePipeline));
            requestBuilder.pipeline(nomePipeline);
        }
    }

    @Override
    public boolean existsIndex(String indice) {
        ExistsRequest existsRequest = new ExistsRequest.Builder().index(indice).build();

        try {
            return elasticsearchClient.indices().exists(existsRequest).value();
        } catch (IOException e) {
            log.error("existsIndex - Erro ao verificar se o índice {} existe  \n mensagem original {}", indice, e.getMessage());
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    @Override
    public void createIndex(String indice, String setting, String mapping) {
        CreateIndexRequest request = new CreateIndexRequest(indice);
        if (nonNull(setting)) {
            request.settings(setting, XContentType.JSON);
        }

        if (nonNull(mapping)) {
            request.mapping(mapping, XContentType.JSON);
        }

        try {
            restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("createIndex - Erro ao criar o índice {} \n mensagem original {}", indice, e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    private SearchHit[] getHits(SearchResponse searchResponse) {
        return searchResponse.getHits().getHits();
    }

    private SearchResponse search(SearchParams searchParams) {
        log.debug("search - Realizando consulta no índice {} com os parâmetros [{}] - possuiCamposDeInclusao? {} ", searchParams.getIndice(), searchParams, searchParams.existemCamposDeInclusao());
        NativeSearchQuery nativeSearchQuery = SearchParamsParser.parse(searchParams);

        SearchSourceBuilder searchSourceBuilder = searchSourceBuilder(nativeSearchQuery);
        searchSourceBuilder.seqNoAndPrimaryTerm(true);

        if (searchParams.existemCamposDeInclusao()) {
            FetchSourceContext fetchSourceContext = new FetchSourceContext(true, searchParams.getCamposDeInclusao(), null);
            searchSourceBuilder.fetchSource(fetchSourceContext);
        } else {
            searchSourceBuilder.fetchSource(true);
        }

        if (searchParams.toString().contains(FullTextBuilder.SELETOR_FULL_TEXT)) searchSourceBuilder.minScore(10);

        if (searchParams.existemCamposStored()) searchSourceBuilder.storedFields(Arrays.stream(searchParams.getCamposStored()).toList());

        SearchRequest searchRequest = new SearchRequest(searchParams.getIndice());
        searchRequest.source(searchSourceBuilder);
        log.debug("search - searchRequest.source(searchSourceBuilder)");
        try {
            return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("search - Erro ao search no índice {} com os parâmetros [{}] \n mensagem original {}", searchParams.getIndice(), searchParams, e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    private CountResponse searchCount(String indice, String params, Pageable pageable, String campoFatorRaqueamento) {
        log.debug("search - Realizando count no índice {} com os parâmetros [{}]  ", indice, params);
        NativeSearchQuery searchQuery = SearchParamsParser.parse(new SearchParams().builder().comIndice(indice).comSpecification(params).comPaginacao(pageable).comCampoFatorRanqueamento(campoFatorRaqueamento).build());
        SearchSourceBuilder searchSourceBuilder = countSourceBuilder(searchQuery);

        log.debug("search - countRequest.source(searchSourceBuilder)");
        try {
            return restHighLevelClient.count(new CountRequest(new String[]{indice}, searchSourceBuilder), RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("search - Erro ao count no índice {} com os parâmetros [{}] \n mensagem original {}", indice, params, e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    @Override
    public List<Aggregation> searchAggregation(SearchParams searchParams) {
        searchParams = searchParams.builder().comPaginacao(PageRequest.of(0, 1)).build();
        NativeSearchQuery searchQuery = SearchParamsParser.parse(searchParams);
        SearchSourceBuilder searchSourceBuilder = searchSourceBuilder(searchQuery);
        searchSourceBuilder.aggregation(AggregationsFactory.of(searchParams.getAgrupamentos()));
        SearchRequest searchRequest = new SearchRequest(searchParams.getIndice());
        searchRequest.source(searchSourceBuilder);
        log.debug("search - searchRequest.source(searchSourceBuilder)");
        try {
            return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT).getAggregations().asList();
        } catch (Exception e) {
            log.error("search - Erro ao search no índice {} com os parâmetros [{}] \n mensagem original {}", searchParams.getIndice(), searchParams, e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    private SearchSourceBuilder searchSourceBuilder(NativeSearchQuery searchQuery) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        QueryBuilder queryBuilder = searchQuery.getQuery();
        int size = searchQuery.getPageable().getPageSize();
        int number = searchQuery.getPageable().getPageNumber();

        searchQuery.getPageable().getSort().iterator().forEachRemaining(s -> {
            SortOrder sortOrder = SortOrder.fromString(s.getDirection().name());
            sortStrategyService.getSortBuildersFor(s)
                    .forEach(builder -> searchSourceBuilder.sort(builder.order(sortOrder)));
        });

        if (searchQuery.getPageable().getSort().equals(Sort.unsorted())) {
            searchSourceBuilder.sort("_score");
        }
        searchSourceBuilder.timeout(new TimeValue(60, TimeUnit.SECONDS));
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.size(size);
        searchSourceBuilder.from(number * size);
        searchSourceBuilder.highlighter(elasticsearchHighlightService.createHighlight(queryBuilder));

        return searchSourceBuilder;
    }

    private SearchSourceBuilder countSourceBuilder(NativeSearchQuery searchQuery) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        QueryBuilder queryBuilder = searchQuery.getQuery();

        searchSourceBuilder.query(queryBuilder);
        return searchSourceBuilder;
    }

    private GetResponse getResponse(GetRequest getRequest) {
        try {
            return restHighLevelClient.get(getRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("Erro em getResponse: ({}) no elasticsearch", getRequest.getDescription(), e);
            throw new IllegalStateException(e);
        }
    }
}