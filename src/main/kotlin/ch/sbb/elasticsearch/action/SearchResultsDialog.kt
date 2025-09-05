package ch.sbb.elasticsearch.action

import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBScrollPane
import javax.swing.*
import java.awt.BorderLayout
import javax.swing.table.DefaultTableModel

//class SearchResultsDialog(results: List<String>) : DialogWrapper(true) {
//    private val resultArea: JTextArea = JTextArea().apply {
//        isEditable = false
//        text = results.joinToString("\n")
//    }
//
//    init {
//        title = "Search Results"
//        init()
//    }
//
//    override fun createCenterPanel(): JComponent? {
//        return JBScrollPane(resultArea)
//    }
//}

class SearchResultsDialog(results: List<Map<String, Any>>) : DialogWrapper(true) {
    private val tableModel: DefaultTableModel
    private val resultTable: JTable

    init {
        title = "Search Results"
        tableModel = DefaultTableModel().apply {
            // Definieren Sie die Spalten, die in der Tabelle angezeigt werden sollen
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
            // Fügen Sie weitere Spalten nach Bedarf hinzu
        }

        // Ergebnisse in das TableModel einfügen
        for (result in results) {
            tableModel.addRow(arrayOf(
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
            ))
        }

        resultTable = JTable(tableModel).apply {
            autoResizeMode = JTable.AUTO_RESIZE_ALL_COLUMNS
        }

        init()
    }

    override fun createCenterPanel(): JComponent? {
        return JBScrollPane(resultTable)
    }
}