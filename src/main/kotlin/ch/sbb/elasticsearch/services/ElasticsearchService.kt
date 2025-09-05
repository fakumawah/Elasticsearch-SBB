package ch.sbb.elasticsearch.services

import org.apache.http.HttpHost
import org.elasticsearch.action.search.SearchRequest
import org.elasticsearch.client.RequestOptions
import org.elasticsearch.client.RestClient
import org.elasticsearch.client.RestClientBuilder
import org.elasticsearch.client.RestHighLevelClient
import org.elasticsearch.index.query.QueryBuilders
import org.elasticsearch.search.SearchHit
import org.elasticsearch.search.builder.SearchSourceBuilder
import org.elasticsearch.client.indices.GetIndexRequest

class ElasticsearchService {

    private val client: RestHighLevelClient

    init {
        val builder: RestClientBuilder = RestClient.builder(
            HttpHost("localhost", 9200, "http")
        )
        client = RestHighLevelClient(builder)
    }

    fun searchIndex(indexName: String, query: String): Array<SearchHit>  {
        val searchSourceBuilder = SearchSourceBuilder()
        if(query == "*") {
            searchSourceBuilder.query(QueryBuilders.matchAllQuery())
        }else{
            searchSourceBuilder.query(QueryBuilders.wildcardQuery("vertragId", "*$query*"))
        }
        searchSourceBuilder.size(100) // Set desired number of results

        val searchRequest = SearchRequest(indexName).source(searchSourceBuilder)
        val response = client.search(searchRequest, RequestOptions.DEFAULT)
        return response.hits.hits
    }

    fun listIndices(): List<String> {
        val resp = client.indices().get(GetIndexRequest("*"), RequestOptions.DEFAULT)
        return resp.indices.toList().sorted()
    }

    fun close() {
        client.close()
    }
}