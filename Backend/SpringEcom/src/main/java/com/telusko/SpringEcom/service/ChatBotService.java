package com.telusko.SpringEcom.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatBotService {

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private ChatClient chatClient;

    public String getBotResponse(String userQuery) throws IOException {
        String promptTemplateString = Files.readString(
                resourceLoader.getResource("classpath:prompts/chatbot-rag-prompt.st")
                        .getFile()
                        .toPath()
        );

        //from the file, we see that we need two things {context} and {userQuery}

        String context = fetchSemanticContext(userQuery);

        //we have to replace the userquery and context
        Map<String, Object> variables =   new HashMap<>();
        variables.put("userQuery" , userQuery);
        variables.put("context", context);

        PromptTemplate promptTemplate = PromptTemplate.builder().
        template(promptTemplateString)
                .variables(variables)
                        .build();


        System.out.println(promptTemplateString);
        return  chatClient.prompt(promptTemplate.create()).call().content();
    }

    public String fetchSemanticContext(String userQuery){
// to be continued from 5:03 (56 lecture)
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(userQuery)
                        .topK(5)
                        .similarityThreshold(0.7f)
                        .build()
        );
        StringBuilder context = new StringBuilder();
        for (Document document: documents){
            context.append(document.getFormattedContent()).append("\n");
        }
        return context.toString();
    }
}
