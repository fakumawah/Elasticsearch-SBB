package ch.sbb.elasticsearch.action

import ch.sbb.elasticsearch.services.ElasticsearchService
import ch.sbb.elasticsearch.toolWindow.ElasticsearchResultsToolWindowFactory
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager
import org.elasticsearch.search.SearchHit

class ElasticsearchAction : AnAction() {

    // For 2
//    override fun actionPerformed(event: AnActionEvent) {
//        val elasticsearchService = ElasticsearchService()
//        val results = mutableListOf<Map<String, Any>>()
//
//        try {
//            // Replace with your actual index name and query
//            val indexName = "aboindex"
//            val query = "*"
//
//            // Perform the search and collect results
//            // Assuming searchIndex returns SearchHits
//            val searchHits = elasticsearchService.searchIndex(indexName, query)
//            for (hit: SearchHit in searchHits) {
//                results.add(hit.sourceAsMap)
//            }
//
//            // Show results in dialog
//            val resultsDialog = SearchResultsDialog(results)
//            resultsDialog.show()
//
//        } catch (e: Exception) {
//            // Handle exceptions (e.g., show an error dialog)
//            showErrorDialog("Error", e.message ?: "An error occurred.")
//        } finally {
//            elasticsearchService.close()
//        }
//    }

    override fun actionPerformed(event: AnActionEvent) {
        val elasticsearchService = ElasticsearchService()
        val results = mutableListOf<Map<String, Any>>()

        try {
            val indexName = "aboindex"
            val query = "*"

            val searchHits = elasticsearchService.searchIndex(indexName, query)
            for (hit: SearchHit in searchHits) {
                results.add(hit.sourceAsMap)
            }

            // Show results in dialog
            val resultsDialog = SearchResultsDialog(results)
            resultsDialog.show()

            val project = event.project ?: throw IllegalStateException("Project is null")
            val toolWindow = ToolWindowManager.getInstance(event.project!!).getToolWindow("ElasticsearchResults")
            if (toolWindow != null) {
                // Assuming you have a way to get the factory instance, e.g., via a singleton or service
                val toolWindowFactory = ch.sbb.elasticsearch.toolWindow.ElasticsearchResultsToolWindowFactoryHolder.factory
                toolWindowFactory?.updateResults(results)
                toolWindow.show(null)
            } else {
                showErrorDialog("Error", "ElasticsearchResults tool window not found.")
            }
        } catch (e: Exception) {
            showErrorDialog("Error", e.message ?: "An error occurred.")
        } finally {
            elasticsearchService.close()
        }
    }

    private fun showErrorDialog(title: String, message: String) {
        val errorDialog = Messages.showMessageDialog(message, title, Messages.getErrorIcon())
    }
}