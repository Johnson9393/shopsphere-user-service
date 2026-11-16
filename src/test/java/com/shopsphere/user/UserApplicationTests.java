package com.shopsphere.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class UserApplicationTests {
    @Autowired
    MockMvc mvc;

    @Test
    void registersAndReadsTheProfile() throws Exception {
        MvcResult created = mvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ada@example.com\",\"password\":\"correct-horse\",\"name\":\"Ada\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String userId = created.getResponse().getContentAsString().split("\"userId\":\"")[1].split("\"")[0];
        mvc.perform(get("/api/v1/users/profile").header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Ada"));
    }
}
