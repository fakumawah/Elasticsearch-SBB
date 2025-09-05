package ch.sbb.elasticsearch.toolWindow

import ch.sbb.elasticsearch.MyBundle
import ch.sbb.elasticsearch.services.ElasticsearchService
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.ui.content.ContentFactory
import javax.swing.JButton

class MyToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val myToolWindow = MyToolWindow(project)
        val content = ContentFactory.getInstance().createContent(myToolWindow.getContent(), null, false)
        toolWindow.contentManager.addContent(content)
    }

    class MyToolWindow(private val project: Project) {
        private val elasticsearchService = project.service<ElasticsearchService>()

        fun getContent() = JBPanel<JBPanel<*>>().apply {
            val label = JBLabel("No data yet")
            add(label)
            add(JButton("Fetch from Elasticsearch").apply {
                addActionListener {
                    // Example: fetch documents from "your_index_name"
//                    val response = elasticsearchService.readIndex("aboindex")
//                    val hits = response.hits.hits
//                    label.text = if (hits.isNotEmpty()) hits[0].sourceAsString else "No documents found"
                }
            })
        }
    }
}