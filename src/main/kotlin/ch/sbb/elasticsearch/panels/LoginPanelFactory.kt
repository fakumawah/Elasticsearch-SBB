package ch.sbb.elasticsearch.panels

import ch.sbb.elasticsearch.components.SearchableComboBox
import ch.sbb.elasticsearch.openshift.OcCommandExecutor
import ch.sbb.elasticsearch.openshift.OcLoginExecutor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.Messages
import java.awt.Component
import java.awt.Dimension
import javax.swing.*

class LoginPanelFactory(
    private val project: Project
) {
    val tokenField = JTextField(5)
    val projectDropdown =
        SearchableComboBox(getProjects()).apply { isVisible = false } // Initially hiddenprojectDropdown = SearchableComboBox(getProjects()).apply { isVisible = false } // Initially hidden
    val serverField = ComboBox(
        arrayOf(
            "https://api.timo03t.sbb-aws-test.net:6443",
            "https://api.timo03p.sbb-aws.net:6443"
        ), 220
    )
    val ocLoginExecutor = OcLoginExecutor()

    val changeProjectButton = JButton("Change Project").apply {
        addActionListener {
            val selectedProject = projectDropdown.selectedItem as? String
            if (selectedProject != null) {
                val executor = OcCommandExecutor()
                try {
                    println("selectedProject: $selectedProject")
                    val output = executor.executeCommand("oc project $selectedProject")
                    Messages.showInfoMessage(project, "Project changed to $selectedProject", "OpenShift")
                    println("Project changed successfully: $output")
                } catch (e: Exception) {
                    Messages.showErrorDialog(project, "Failed to change project: ${e.message}", "OpenShift")
                }
            }
        }
    }

    val ocLoginButton = JButton("OC Login").apply {
        alignmentX = Component.LEFT_ALIGNMENT
        addActionListener {
            val token = tokenField.text.trim()
            val server = (serverField.selectedItem as? String)?.trim().orEmpty()
            if (token.isEmpty() || server.isEmpty()) {
                Messages.showWarningDialog(project, "Token and Server are required.", "OpenShift Login")
                return@addActionListener
            }
            val loginSuccess = ocLoginExecutor.performLogin(token, server)
            if (loginSuccess) {
                // Fetch projects and update dropdown
                val projects = getProjects()
                projectDropdown.removeAllItems()
                projects.forEach { projectDropdown.addItem(it) }
                projectDropdown.isVisible = true
                changeProjectButton.isVisible = true
                projectDropdown.parent?.revalidate()
                projectDropdown.parent?.repaint()
            } else {
                projectDropdown.isVisible = false
                changeProjectButton.isVisible = false
            }
        }
    }

    val openShiftPanel: JPanel = createOpenShiftPanel(ocLoginButton)
    val projectPanel: JPanel = createProjectPanel(changeProjectButton)

    private fun createOpenShiftPanel(loginButton: JButton): JPanel {
        return JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            alignmentX = Component.LEFT_ALIGNMENT
            add(JLabel("Token:").apply { alignmentX = Component.LEFT_ALIGNMENT })
            add(tokenField.apply {
                preferredSize = Dimension(300, 25)
                minimumSize = preferredSize
                maximumSize = Dimension(300, 25)
                alignmentX = Component.LEFT_ALIGNMENT
            })
            add(JLabel("Server:").apply { alignmentX = Component.LEFT_ALIGNMENT })
            add(serverField.apply {
                preferredSize = Dimension(300, 25)
                minimumSize = preferredSize
                maximumSize = Dimension(300, 25)
                alignmentX = Component.LEFT_ALIGNMENT
            })
            add(loginButton)
        }
    }

    /**
     * Helper to fetch OpenShift projects using oc command.
     * Returns an array of project names (empty array on error).
     */
    private fun getProjects(): Array<String> {
        // Fetch the list of projects from OpenShift
        return try {
            val command = "oc projects"
            val executor = OcCommandExecutor()
            val output = executor.executeCommand(command)
            output.split("\n")
                .filter { it.isNotEmpty() && !it.startsWith("NAME") }
                .map { it.trim().removePrefix("*").trimStart() } // Remove leading * and whitespace
                .toTypedArray()
        } catch (e: Exception) {
            println("Failed to fetch projects: ${e.message}")
            arrayOf() // Return an empty array on failure
        }
    }

    /**
     * Creates the Project panel (dropdown + change project button).
     */
    private fun createProjectPanel(changeProjectButton: JButton): JPanel {
        return JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            alignmentX = Component.LEFT_ALIGNMENT
            add(JLabel("Project:").apply {
                alignmentX = Component.LEFT_ALIGNMENT
                isVisible = false // Initially hidden
            })
            add(projectDropdown.apply {
                preferredSize = Dimension(300, 25)
                minimumSize = preferredSize
                maximumSize = Dimension(300, 25)
                alignmentX = Component.LEFT_ALIGNMENT
                isVisible = false // Initially hidden
            })
            add(changeProjectButton.apply {
                alignmentX = Component.LEFT_ALIGNMENT
                isVisible = false // Initially hidden
            })
        }
    }
}