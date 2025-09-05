package ch.sbb.elasticsearch.components

import javax.swing.JComboBox
import javax.swing.JTextField
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener
import javax.swing.plaf.basic.BasicComboBoxEditor

class SearchableComboBox<T>(items: Array<T>) : JComboBox<T>(items) {
    private val originalItems = items.toList()
    private val textField = JTextField()

    init {
        setEditable(true)
        setEditor(object : BasicComboBoxEditor() {
            override fun getEditorComponent() = textField
        })

        // Set initial text to selected item
        selectedItem?.let { textField.text = it.toString() }

        // Update textField when selection changes
        addActionListener {
            selectedItem?.let { textField.text = it.toString() }
        }

        textField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent) = filterItems(textField.text)
            override fun removeUpdate(e: DocumentEvent) = filterItems(textField.text)
            override fun changedUpdate(e: DocumentEvent) = filterItems(textField.text)
        })
    }

    private fun filterItems(filter: String) {
        val filteredItems = originalItems.filter { it.toString().contains(filter, ignoreCase = true) }
        removeAllItems()
        for (item in filteredItems) {
            addItem(item)
        }
        if (filteredItems.isNotEmpty()) {
            showPopup()
        }
    }
}