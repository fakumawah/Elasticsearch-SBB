package ch.sbb.elasticsearch.toolWindow

import ch.sbb.elasticsearch.panels.LoginPanelFactory
import ch.sbb.elasticsearch.panels.SearchPanelFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBScrollPane
import java.awt.Component
import java.awt.Dimension
import javax.swing.*
import javax.swing.table.DefaultTableModel

class ElasticsearchResultsToolWindowFactory : ToolWindowFactory {
    private lateinit var tableModel: DefaultTableModel
    private lateinit var resultTable: JTable
    private lateinit var searchPanelFactory: SearchPanelFactory
    private lateinit var ocLoginPanelFactory: LoginPanelFactory

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        ElasticsearchResultsToolWindowFactoryHolder.factory = this

        // 1) ScrollPanel - Demo
        tableModel = DefaultTableModel().apply {
            addColumn("ID")
            addColumn("Aboinhaber Name")
            addColumn("Aboinhaber Vorname")
            addColumn("Letzter Moeglicher Kuendigungstag")
            addColumn("Bezahlt Bis")
            addColumn("Rechnungsstelle Bezeichnung")
            addColumn("Rechnungsstelle Id")
            addColumn("kostenzuordnung Bezeichnung")
            addColumn("Besteller GeschaeftsEmail")
            addColumn("Hash Leistungsvertrag")
            addColumn("Hash TravelCard")
            addColumn("Vertrag Id")
            addColumn("Besteller TkId")
            addColumn("Besteller Name")
            addColumn("Besteller Vorname")
            addColumn("HalbTax")
            addColumn("Status")
        }

        resultTable = JTable(tableModel).apply {
            autoResizeMode = JTable.AUTO_RESIZE_ALL_COLUMNS
            fillsViewportHeight = true
        }

        val scrollPane = JBScrollPane(resultTable)

        val searchController = ElasticsearchSearchController(
            project,
            ::updateResults,
            ::showErrorDialog
        )

        // Search UI
        searchPanelFactory = SearchPanelFactory(project) {
            searchController.performSearch(
                searchPanelFactory.indexField.text,
                searchPanelFactory.queryField.text
            )
        }
        val searchPanel = searchPanelFactory.searchPanel

        // 3) OcLoginPanel
        ocLoginPanelFactory = LoginPanelFactory(project)
        val ocStatusPanel = ocLoginPanelFactory.ocLoginExecutor

        // Create separate panels for OpenShift commands and project management
        val openShiftPanel = ocLoginPanelFactory.openShiftPanel
        val projectPanel = ocLoginPanelFactory.projectPanel

        // Upper panel
        val upperPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.X_AXIS)
            add(openShiftPanel)  // Add the OpenShift command panel
            add(Box.createHorizontalStrut(20)) // Space between panels
            add(projectPanel)     // Add the project management panel
        }
        upperPanel.alignmentX = Component.LEFT_ALIGNMENT

        // Top panel
        val topPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            add(upperPanel)     // Add upper panel
            add(Box.createVerticalStrut(8))
            add(ocStatusPanel)
        }
        topPanel.alignmentX = Component.LEFT_ALIGNMENT

        // Main panel
        val mainPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            add(topPanel) // Add the top panel with OpenShift and project panels
            // Add a big horizontal separator
            add(JSeparator().apply {
                preferredSize = Dimension(800, 12) // Width and thickness
                maximumSize = Dimension(Short.MAX_VALUE.toInt(), 12)
                alignmentX = Component.LEFT_ALIGNMENT
            })
            add(Box.createRigidArea(Dimension(0, 10))) // Optional spacing
            add(searchPanel)
            add(Box.createRigidArea(Dimension(0, 10))) // Optional spacing
            add(scrollPane)
        }

        toolWindow.contentManager.removeAllContents(true)
        val resultsContent = toolWindow.contentManager.factory.createContent(mainPanel, "Results", false)
        toolWindow.contentManager.addContent(resultsContent)
    }

    fun updateResults(results: List<Map<String, Any>>) {
        // Clear existing rows
        tableModel.setRowCount(0)

        // Add new rows
        for (result in results) {
            tableModel.addRow(
                arrayOf(
                    result["id"],
                    result["aboinhaberName"],
                    result["aboinhaberVorname"],
                    result["letzterMoeglicherKuendigungstag"],
                    result["bezahltBis"],
                    result["rechnungsstelleBezeichnung"],
                    result["rechnungsstelleId"],
                    result["kostenzuordnungBezeichnung"],
                    result["bestellerGeschaeftsEmail"],
                    result["hashLeistungsvertrag"],
                    result["hashTravelCard"],
                    result["vertragId"],
                    result["bestellerTkId"],
                    result["bestellerName"],
                    result["bestellerVorname"],
                    result["halbTax"],
                    result["status"]
                )
            )
        }
    }

    private fun showErrorDialog(project: Project, title: String, message: String) {
        Messages.showMessageDialog(project, message, title, Messages.getErrorIcon())
    }
}