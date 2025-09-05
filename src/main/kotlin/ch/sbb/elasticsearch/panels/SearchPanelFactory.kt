package ch.sbb.elasticsearch.panels

import com.intellij.openapi.project.Project
import java.awt.Component
import java.awt.Dimension
import javax.swing.JButton
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JTextField
import javax.swing.BoxLayout

class SearchPanelFactory(
    private val project: Project,
    private val performSearch: () -> Unit
) {
    val indexField = JTextField(80)
    val queryField = JTextField(80)
    val searchButton = JButton("Search").apply {
        addActionListener { performSearch() }
    }
    val searchPanel: JPanel = createSearchPanel()

    private fun createSearchPanel(): JPanel {
        return JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            alignmentX = Component.LEFT_ALIGNMENT
            add(JLabel("Index Name:").apply { alignmentX = Component.LEFT_ALIGNMENT })
            add(indexField.apply {
                preferredSize = Dimension(300, 25)
                minimumSize = preferredSize
                maximumSize = Dimension(300, 25)
                alignmentX = Component.LEFT_ALIGNMENT
            })
            add(JLabel("Query:").apply { alignmentX = Component.LEFT_ALIGNMENT })
            add(queryField.apply {
                preferredSize = Dimension(300, 25)
                minimumSize = preferredSize
                maximumSize = Dimension(300, 25)
                alignmentX = Component.LEFT_ALIGNMENT
            })
            add(searchButton)
        }
    }
}