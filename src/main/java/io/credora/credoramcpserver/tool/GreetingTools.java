package io.credora.credoramcpserver.tool;


import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class GreetingTools {

    @McpTool(
            name = "greet",
            description = "Generate a greeting for a person"
    )
    public String greet(
            @McpToolParam(
                    description = "Name of the person",
                    required = true
            )
            String name
    ) {
        return "Hello, " + name + "!";
    }
}