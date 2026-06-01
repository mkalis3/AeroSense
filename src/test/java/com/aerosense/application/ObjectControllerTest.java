package com.aerosense.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ObjectController.class)
@ContextConfiguration(classes = ObjectController.class)
public class ObjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ObjectMessageService objectService;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createObject_shouldReturnCreatedObject() throws Exception {
        ObjectBoundary object = new ObjectBoundary();

        UserID createdBy = new UserID();
        createdBy.setSystemID("testSystem");
        createdBy.setEmail("test@example.com");
        object.setCreatedBy(createdBy);

        when(objectService.create(any(), any())).thenReturn(object);

        mockMvc.perform(post("/objects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(object)))
                .andExpect(status().isOk());
    }

    @Test
    void updateObject_shouldSucceed() throws Exception {
        ObjectBoundary object = new ObjectBoundary();
        doNothing().when(objectService).update(anyString(), any(), any());

        mockMvc.perform(put("/objects/system1/1").param("userSystemID", "sys").param("userEmail", "test@example.com")
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(object)))
                .andExpect(status().isOk());
    }

    @Test
    void getObject_shouldReturnObject() throws Exception {
        ObjectBoundary object = new ObjectBoundary();

        when(objectService.getById(eq("1"), any())).thenReturn(object);

        mockMvc.perform(get("/objects/sys/1").param("userSystemID", "sys").param("userEmail", "email"))
                .andExpect(status().isOk());
    }

    @Test
    void getAllObjects_shouldReturnList() throws Exception {
        when(objectService.getAll(any(), anyInt(), anyInt()))
                .thenReturn(Collections.singletonList(new ObjectBoundary()));

        mockMvc.perform(get("/objects").param("userSystemID", "sys").param("userEmail", "test@example.com")
                .param("size", "5").param("page", "0")).andExpect(status().isOk());
    }

    @Test
    void bindChildToParent_shouldSucceed() throws Exception {
        doNothing().when(objectService).bindObjects(anyString(), anyString(), anyString(), anyString(), any());

        ObjectChildIdBoundary child = new ObjectChildIdBoundary("childSys", "childId");

        mockMvc.perform(put("/objects/parentSys/parentId/children").param("userSystemID", "sys")
                .param("userEmail", "test@example.com").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(child))).andExpect(status().isOk());
    }

    @Test
    void getChildrenOfObject_shouldReturnList() throws Exception {
        when(objectService.getChildren(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(get("/objects/parentSys/parentId/children").param("userSystemID", "sys").param("userEmail",
                "test@example.com")).andExpect(status().isOk());
    }

    @Test
    void getParentsOfObject_shouldReturnList() throws Exception {
        when(objectService.getParents(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(get("/objects/childSys/childId/parents").param("userSystemID", "sys").param("userEmail",
                "test@example.com")).andExpect(status().isOk());
    }

    @Test
    void getObjectsByAliasPattern_shouldReturnList() throws Exception {
        when(objectService.searchByAliasPattern(any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(get("/objects/search/byAliasPattern/test").param("userSystemID", "sys").param("userEmail",
                "test@example.com")).andExpect(status().isOk());
    }

    @Test
    void getObjectsByAlias_shouldReturnList() throws Exception {
        when(objectService.searchByAlias(any(), any(), anyInt(), anyInt())).thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(
                get("/objects/search/byAlias/test").param("userSystemID", "sys").param("userEmail", "test@example.com"))
                .andExpect(status().isOk());
    }

    @Test
    void searchByType_shouldReturnList() throws Exception {
        when(objectService.searchByType(any(), any(), anyInt(), anyInt())).thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(get("/objects/search/byType/myType").param("userSystemID", "sys").param("userEmail",
                "test@example.com")).andExpect(status().isOk());
    }

    @Test
    void searchByStatus_shouldReturnList() throws Exception {
        when(objectService.searchByStatus(any(), any(), anyInt(), anyInt())).thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(get("/objects/search/byStatus/active").param("userSystemID", "sys").param("userEmail",
                "test@example.com")).andExpect(status().isOk());
    }

    @Test
    void searchByTypeAndStatus_shouldReturnList() throws Exception {
        when(objectService.searchByTypeAndStatus(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of(new ObjectBoundary()));

        mockMvc.perform(get("/objects/search/byTypeAndStatus/myType/active").param("userSystemID", "sys")
                .param("userEmail", "test@example.com")).andExpect(status().isOk());
    }
}
