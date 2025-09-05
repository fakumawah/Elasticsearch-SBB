package ch.sbb.elasticsearch.toolWindow

import ch.sbb.elasticsearch.services.ElasticsearchService
import com.intellij.openapi.project.Project
import org.elasticsearch.search.SearchHit

class ElasticsearchSearchController(
    private val project: Project,
    private val updateResults: (List<Map<String, Any>>) -> Unit,
    private val showErrorDialog: (Project, String, String) -> Unit
) {
    fun performSearch(indexName: String, query: String) {
        val elasticsearchService = ElasticsearchService()
        try {
            println("Query: $query")
            val searchHits = elasticsearchService.searchIndex(indexName, query)
            val results = searchHits.map(SearchHit::getSourceAsMap)
            updateResults(results)
        } catch (e: Exception) {
            showErrorDialog(project, "Error", e.message ?: "An error occurred.")
            e.printStackTrace()
        } finally {
            elasticsearchService.close()
        }
    }
}