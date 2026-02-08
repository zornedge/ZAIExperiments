package com.zornedge.zaiexperiments;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class HtmlExperimentLogger implements Closeable {

    private final Path path;
    private final List<ExperimentRow> rows;
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    public HtmlExperimentLogger(Path path) throws IOException {
        this.path = path;
        this.rows = new ArrayList<>();

        // Load existing rows if file exists
        if (Files.exists(path)) {
            // For simplicity, we'll just append.
            // In production, you could parse existing HTML to preserve old rows
        }
    }

    public void logRow(
            String model,
            GenerationConfig config,
            String inputText,
            String outputText,
            String jsonInput,
            String jsonOutput
    ) {
        rows.add(new ExperimentRow(
                Instant.now(),
                model,
                config.temperature(),
                config.topP(),
                config.topK(),
                config.repetitionPenalty(),
                config.maxTokens(),
                inputText,
                outputText,
                jsonInput,
                jsonOutput
        ));
    }

    @Override
    public void close() throws IOException {
        writeHtmlFile();
    }

    private void writeHtmlFile() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write(generateHtml());
        }
    }

    private String generateHtml() {
        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>LLM Experiment Results</title>\n");
        html.append("    <style>\n");
        html.append(getStyles());
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append("    <div class=\"container\">\n");
        html.append("        <h1>🧪 LLM Experiment Log</h1>\n");
        html.append("        <div class=\"info-bar\">\n");
        html.append("            <span>Total Experiments: <strong>").append(rows.size()).append("</strong></span>\n");
        html.append("            <span>Last Updated: <strong>").append(TIME_FORMATTER.format(Instant.now())).append("</strong></span>\n");
        html.append("            <button onclick=\"location.reload()\" class=\"refresh-btn\">↻ Refresh</button>\n");
        html.append("        </div>\n");
        html.append("        <table>\n");
        html.append("            <thead>\n");
        html.append("                <tr>\n");
        html.append("                    <th>Timestamp</th>\n");
        html.append("                    <th>Model</th>\n");
        html.append("                    <th>Temp</th>\n");
        html.append("                    <th>Top-P</th>\n");
        html.append("                    <th>Top-K</th>\n");
        html.append("                    <th>Rep Penalty</th>\n");
        html.append("                    <th>Max Tokens</th>\n");
        html.append("                    <th>Input</th>\n");
        html.append("                    <th>Output</th>\n");
        html.append("                    <th>Actions</th>\n");
        html.append("                </tr>\n");
        html.append("            </thead>\n");
        html.append("            <tbody>\n");

        // Reverse order so newest appears first
        int displayOrder = 0;
        for (int i = rows.size() - 1; i >= 0; i--) {
            ExperimentRow row = rows.get(i);
            html.append(generateRowHtml(row, displayOrder++));
        }

        html.append("            </tbody>\n");
        html.append("        </table>\n");
        html.append("    </div>\n");
        html.append(getJavaScript());
        html.append("</body>\n");
        html.append("</html>\n");

        return html.toString();
    }

    private String generateRowHtml(ExperimentRow row, int index) {
        StringBuilder html = new StringBuilder();
        String tempColor = getTempColor(row.temperature);

        html.append("                <tr>\n");
        html.append("                    <td class=\"timestamp\">").append(TIME_FORMATTER.format(row.timestamp)).append("</td>\n");
        html.append("                    <td class=\"model\">").append(escapeHtml(shortenModel(row.model))).append("</td>\n");
        html.append("                    <td class=\"temp\" style=\"background-color: ").append(tempColor).append("\">").append(row.temperature).append("</td>\n");
        html.append("                    <td>").append(row.topP).append("</td>\n");
        html.append("                    <td>").append(row.topK).append("</td>\n");
        html.append("                    <td>").append(row.repetitionPenalty).append("</td>\n");
        html.append("                    <td>").append(row.maxTokens).append("</td>\n");
        html.append("                    <td class=\"text-content\">\n");
        html.append("                        <div class=\"expandable\" id=\"input-").append(index).append("\">").append(escapeHtml(truncate(row.input, 100))).append("</div>\n");
        html.append("                        <pre class=\"hidden-data\" id=\"input-").append(index).append("-full\">").append(escapeHtml(row.input)).append("</pre>\n");
        html.append("                    </td>\n");
        html.append("                    <td class=\"text-content\">\n");
        html.append("                        <div class=\"expandable\" id=\"output-").append(index).append("\">").append(escapeHtml(truncate(row.output, 200))).append("</div>\n");
        html.append("                        <pre class=\"hidden-data\" id=\"output-").append(index).append("-full\">").append(escapeHtml(row.output)).append("</pre>\n");
        html.append("                    </td>\n");
        html.append("                    <td class=\"actions\">\n");
        html.append("                        <button onclick=\"toggleExpandFromHidden('input-").append(index).append("')\">📄 Input</button>\n");
        html.append("                        <button onclick=\"toggleExpandFromHidden('output-").append(index).append("')\">📄 Output</button>\n");
        html.append("                        <button onclick=\"showJsonFromHidden(").append(index).append(")\">{ } JSON</button>\n");
        html.append("                        <pre class=\"hidden-data\" id=\"json-req-").append(index).append("\">").append(escapeHtml(row.jsonRequest)).append("</pre>\n");
        html.append("                        <pre class=\"hidden-data\" id=\"json-res-").append(index).append("\">").append(escapeHtml(row.jsonResponse)).append("</pre>\n");
        html.append("                    </td>\n");
        html.append("                </tr>\n");

        return html.toString();
    }

    private String getStyles() {
        return """
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }
            
            body {
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                padding: 20px;
                min-height: 100vh;
            }
            
            .container {
                max-width: 1600px;
                margin: 0 auto;
                background: white;
                border-radius: 12px;
                box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                padding: 30px;
            }
            
            h1 {
                color: #333;
                margin-bottom: 20px;
                font-size: 32px;
            }
            
            .info-bar {
                display: flex;
                justify-content: space-between;
                align-items: center;
                padding: 15px;
                background: #f8f9fa;
                border-radius: 8px;
                margin-bottom: 20px;
                flex-wrap: wrap;
                gap: 10px;
            }
            
            .info-bar span {
                color: #555;
            }
            
            .info-bar strong {
                color: #667eea;
            }
            
            .refresh-btn {
                background: #667eea;
                color: white;
                border: none;
                padding: 8px 16px;
                border-radius: 6px;
                cursor: pointer;
                font-weight: 600;
                transition: all 0.2s;
            }
            
            .refresh-btn:hover {
                background: #5568d3;
                transform: translateY(-1px);
            }
            
            table {
                width: 100%;
                border-collapse: collapse;
                font-size: 13px;
            }
            
            thead {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
                position: sticky;
                top: 0;
                z-index: 10;
            }
            
            th {
                padding: 12px 8px;
                text-align: left;
                font-weight: 600;
                text-transform: uppercase;
                font-size: 11px;
                letter-spacing: 0.5px;
            }
            
            td {
                padding: 12px 8px;
                border-bottom: 1px solid #e9ecef;
                vertical-align: top;
            }
            
            tr:hover {
                background-color: #f8f9fa;
            }
            
            .timestamp {
                white-space: nowrap;
                color: #666;
                font-size: 12px;
            }
            
            .model {
                font-family: 'Monaco', 'Courier New', monospace;
                font-size: 11px;
                color: #495057;
                max-width: 200px;
                word-break: break-word;
            }
            
            .temp {
                font-weight: 700;
                text-align: center;
                border-radius: 4px;
                padding: 6px !important;
            }
            
            .text-content {
                max-width: 400px;
                font-size: 12px;
                line-height: 1.6;
            }
            
            .expandable {
                max-height: 120px;
                overflow: hidden;
                position: relative;
                white-space: pre-wrap;
                word-break: break-word;
            }
            
            .expandable.expanded {
                max-height: none;
            }
            
            .hidden-data {
                display: none !important;
                visibility: hidden;
            }
            
            .actions {
                white-space: nowrap;
            }
            
            .actions button {
                background: #e9ecef;
                border: none;
                padding: 6px 10px;
                margin: 2px;
                border-radius: 4px;
                cursor: pointer;
                font-size: 11px;
                transition: all 0.2s;
            }
            
            .actions button:hover {
                background: #667eea;
                color: white;
                transform: translateY(-1px);
            }
            
            .modal {
                display: none;
                position: fixed;
                z-index: 1000;
                left: 0;
                top: 0;
                width: 100%;
                height: 100%;
                background-color: rgba(0,0,0,0.7);
                animation: fadeIn 0.2s;
            }
            
            @keyframes fadeIn {
                from { opacity: 0; }
                to { opacity: 1; }
            }
            
            .modal-content {
                background-color: white;
                margin: 5% auto;
                padding: 30px;
                border-radius: 12px;
                width: 80%;
                max-width: 900px;
                max-height: 80vh;
                overflow-y: auto;
                box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                animation: slideIn 0.3s;
            }
            
            @keyframes slideIn {
                from {
                    transform: translateY(-50px);
                    opacity: 0;
                }
                to {
                    transform: translateY(0);
                    opacity: 1;
                }
            }
            
            .close {
                color: #aaa;
                float: right;
                font-size: 32px;
                font-weight: bold;
                cursor: pointer;
                line-height: 20px;
            }
            
            .close:hover {
                color: #000;
            }
            
            pre {
                background: #f8f9fa;
                padding: 15px;
                border-radius: 6px;
                overflow-x: auto;
                font-size: 12px;
                line-height: 1.5;
            }
            
            .json-section {
                margin: 20px 0;
            }
            
            .json-section h3 {
                color: #667eea;
                margin-bottom: 10px;
            }
            """;
    }

    private String getJavaScript() {
        return """
            <div id="jsonModal" class="modal">
                <div class="modal-content">
                    <span class="close" onclick="closeModal()">&times;</span>
                    <div id="jsonContent"></div>
                </div>
            </div>
            
            <script>
                function toggleExpandFromHidden(prefix) {
                    const displayElem = document.getElementById(prefix);
                    const hiddenElem = document.getElementById(prefix + '-full');
                    
                    if (!displayElem || !hiddenElem) {
                        console.error('Could not find elements:', prefix);
                        return;
                    }
                    
                    const fullText = hiddenElem.textContent;
                    
                    if (displayElem.classList.contains('expanded')) {
                        displayElem.classList.remove('expanded');
                        const maxLen = prefix.includes('input') ? 100 : 200;
                        displayElem.textContent = fullText.substring(0, maxLen) + (fullText.length > maxLen ? '...' : '');
                    } else {
                        displayElem.classList.add('expanded');
                        displayElem.textContent = fullText;
                    }
                }
                
                function showJsonFromHidden(index) {
                    const reqElem = document.getElementById('json-req-' + index);
                    const resElem = document.getElementById('json-res-' + index);
                    
                    if (!reqElem || !resElem) {
                        console.error('Could not find JSON elements for index:', index);
                        return;
                    }
                    
                    const request = reqElem.textContent;
                    const response = resElem.textContent;
                    
                    const modal = document.getElementById('jsonModal');
                    const content = document.getElementById('jsonContent');
                    
                    let html = '<div class="json-section">';
                    html += '<h3>📤 Request JSON</h3>';
                    html += '<pre>' + escapeHtml(formatJson(request)) + '</pre>';
                    html += '</div>';
                    html += '<div class="json-section">';
                    html += '<h3>📥 Response JSON</h3>';
                    html += '<pre>' + escapeHtml(formatJson(response)) + '</pre>';
                    html += '</div>';
                    
                    content.innerHTML = html;
                    modal.style.display = 'block';
                }
                
                function closeModal() {
                    document.getElementById('jsonModal').style.display = 'none';
                }
                
                function formatJson(jsonStr) {
                    try {
                        const obj = JSON.parse(jsonStr);
                        return JSON.stringify(obj, null, 2);
                    } catch (e) {
                        return jsonStr;
                    }
                }
                
                function escapeHtml(text) {
                    const div = document.createElement('div');
                    div.textContent = text;
                    return div.innerHTML;
                }
                
                window.onclick = function(event) {
                    const modal = document.getElementById('jsonModal');
                    if (event.target == modal) {
                        closeModal();
                    }
                }
                
                // Auto-refresh every 30 seconds (optional - comment out if annoying)
                // setTimeout(() => location.reload(), 30000);
            </script>
            """;
    }

    private String getTempColor(double temp) {
        if (temp <= 0.5) return "#d4edda"; // Green - very conservative
        if (temp <= 0.8) return "#d1ecf1"; // Light blue - moderate
        if (temp <= 1.0) return "#fff3cd"; // Yellow - balanced
        if (temp <= 1.2) return "#ffe5b4"; // Light orange - creative
        return "#f8d7da"; // Light red - wild
    }

    private String shortenModel(String model) {
        if (model.length() > 40) {
            return model.substring(0, 37) + "...";
        }
        return model;
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen) + "...";
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeForJs(String text) {
        if (text == null) return "";
        return text
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("`", "\\`")
                .replace("</", "<\\/");  // Prevent breaking out of script tags
    }

    private record ExperimentRow(
            Instant timestamp,
            String model,
            double temperature,
            double topP,
            int topK,
            double repetitionPenalty,
            int maxTokens,
            String input,
            String output,
            String jsonRequest,
            String jsonResponse
    ) {}
}