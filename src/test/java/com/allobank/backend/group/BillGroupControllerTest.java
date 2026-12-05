package com.allobank.backend.group;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BillGroupControllerTest {
        @Autowired
        private MockMvc mockMvc;

        @Test
        void createsGroupAndExpense() throws Exception {
                String groupResponse = mockMvc.perform(post("/api/groups")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                        "name": "Weekend trip",
                                                        "participants": ["Alice", "Bob"]
                                                }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.name").value("Weekend trip"))
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                String groupId = groupResponse.replaceAll(".*\\\"id\\\":\\\"([^\\\"]+)\\\".*", "$1");

                mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                        "description": "Lunch",
                                                        "payer": "Alice",
                                                        "amount": 120.50,
                                                        "beneficiaries": ["Alice", "Bob"]
                                                }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.amount").value(120.50))
                                .andExpect(jsonPath("$.payer").value("Alice"));
        }

        @Test
        void rejectsExpenseForUnknownParticipant() throws Exception {
                String groupResponse = mockMvc.perform(post("/api/groups")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Dinner\",\"participants\":[\"Alice\"]}"))
                                .andExpect(status().isCreated())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();
                String groupId = groupResponse.replaceAll(".*\\\"id\\\":\\\"([^\\\"]+)\\\".*", "$1");

                mockMvc.perform(post("/api/groups/{groupId}/expenses", groupId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                        "description": "Lunch",
                                                        "payer": "Bob",
                                                        "amount": 10.00,
                                                        "beneficiaries": ["Alice"]
                                                }
                                                """))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value("payer must be a group participant"));
        }

        @Test
        void rejectsInvalidGroup() throws Exception {
                mockMvc.perform(post("/api/groups")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"\",\"participants\":[]}"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400));
        }
}
