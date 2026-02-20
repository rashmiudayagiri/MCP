package com.adusa.mcpserver;

import java.util.List;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpserverApplication {

	public static void main(String[] args) {
		SpringApplication.run(McpserverApplication.class, args);
	}

	// Return list of MCP tool callbacks to be registered with the MCP server
	@Bean
	public List<ToolCallback> mcptools(ProductService productService) {
		return List.of(ToolCallbacks.from(productService));
	}
}
