package com.kvs.erp.communication.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.kvs.erp.communication.dto.DocumentAccessRequest;
import com.kvs.erp.communication.dto.DocumentActivityRequest;
import com.kvs.erp.communication.dto.DocumentFolderRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DocumentLibraryIntegrationTest extends CommunicationTestSupport {

    @Test
    @DisplayName("Documents: create a folder, upload a file, change who can view it and read its access history")
    void testDocumentLibrary() throws Exception {
        String admin = token("SUPER_ADMIN", "u1111111-1111-1111-1111-111111111111");
        String teacher = token("TEACHER");

        DocumentFolderRequest folderReq = DocumentFolderRequest.builder()
                .tenantId(tenantId).name("School policies").defaultAccess("ALL_STAFF").build();
        postJson("/documents/folders", teacher, folderReq).andExpect(status().isForbidden());
        JsonNode folder = data(postJson("/documents/folders", admin, folderReq).andExpect(status().isCreated()));
        String folderId = folder.get("folderId").asText();
        postJson("/documents/folders", admin, folderReq).andExpect(status().isConflict());

        // Folder settings: new uploads are visible to staff and parents
        folderReq.setDefaultAccess("STAFF_AND_PARENTS");
        assertThat(data(putJson("/documents/folders/" + folderId, admin, folderReq).andExpect(status().isOk()))
                .get("defaultAccess").asText()).isEqualTo("STAFF_AND_PARENTS");

        byte[] pdf = "%PDF-1.4 safeguarding".getBytes(StandardCharsets.US_ASCII);
        JsonNode doc = data(mockMvc.perform(multipart(BASE + "/documents/folders/" + folderId + "/files")
                        .file(new MockMultipartFile("file", "Safeguarding policy 2026.pdf", "application/pdf", pdf))
                        .param("ownerUserId", "u1111111-1111-1111-1111-111111111111")
                        .param("ownerName", "Helen Morris")
                        .header("Authorization", admin))
                .andExpect(status().isCreated()));
        String docId = doc.get("documentId").asText();
        assertThat(doc.get("accessLevel").asText()).isEqualTo("STAFF_AND_PARENTS");
        assertThat(doc.get("sizeBytes").asLong()).isEqualTo(pdf.length);
        assertThat(doc.get("hasContent").asBoolean()).isTrue();

        mockMvc.perform(get(BASE + "/documents/" + docId + "/content").header("Authorization", teacher))
                .andExpect(status().isOk()).andExpect(content().bytes(pdf));

        JsonNode list = data(getAs("/documents", teacher, "tenantId", tenantId.toString(), "folderId", folderId).andExpect(status().isOk()));
        assertThat(list.size()).isEqualTo(1);
        JsonNode folders = data(getAs("/documents/folders", teacher, "tenantId", tenantId.toString()).andExpect(status().isOk()));
        assertThat(folders.get(0).get("documentCount").asLong()).isEqualTo(1);

        putJson("/documents/" + docId + "/access", admin, new DocumentAccessRequest("BOGUS", "Rajesh Admin")).andExpect(status().isBadRequest());
        assertThat(data(putJson("/documents/" + docId + "/access", admin, new DocumentAccessRequest("ALL_STAFF", "Rajesh Admin"))
                .andExpect(status().isOk())).get("accessLevel").asText()).isEqualTo("ALL_STAFF");

        postJson("/documents/" + docId + "/access-log", teacher, new DocumentActivityRequest("Kavya Nair", "Share link copied", true))
                .andExpect(status().isCreated());
        JsonNode history = data(getAs("/documents/" + docId + "/access-log", teacher).andExpect(status().isOk()));
        assertThat(history.size()).isEqualTo(3);
        assertThat(history.get(0).get("action").asText()).isEqualTo("Share link copied");
        assertThat(data(getAs("/documents", teacher, "tenantId", tenantId.toString())).get(0).get("isShared").asBoolean()).isTrue();
    }

    @Test
    @DisplayName("Documents: saved in the shared file store; a fake PDF is refused; access level decides who sees and opens it")
    void testLibraryStorageAndAccess() throws Exception {
        String admin = token("SUPER_ADMIN", "u2222222-2222-2222-2222-222222222222");
        String teacher = token("TEACHER");
        String parent = token("PARENT");
        String principal = token("PRINCIPAL");

        DocumentFolderRequest folderReq = DocumentFolderRequest.builder()
                .tenantId(tenantId).name("Board papers " + run).defaultAccess("ALL_STAFF").build();
        String folderId = data(postJson("/documents/folders", admin, folderReq).andExpect(status().isCreated()))
                .get("folderId").asText();

        byte[] pdf = "%PDF-1.4 board minutes".getBytes(StandardCharsets.US_ASCII);
        JsonNode minutes = data(mockMvc.perform(multipart(BASE + "/documents/folders/" + folderId + "/files")
                        .file(new MockMultipartFile("file", "Board minutes.pdf", "application/pdf", pdf))
                        .header("Authorization", admin))
                .andExpect(status().isCreated()));
        String minutesId = minutes.get("documentId").asText();
        assertThat(minutes.get("hasContent").asBoolean()).isTrue();
        assertThat(minutes.get("sizeBytes").asLong()).isEqualTo(pdf.length);

        mockMvc.perform(multipart(BASE + "/documents/folders/" + folderId + "/files")
                        .file(new MockMultipartFile("file", "fake.pdf", "application/pdf", "<html>not a pdf".getBytes()))
                        .header("Authorization", admin))
                .andExpect(status().isBadRequest());

        putJson("/documents/" + minutesId + "/access", admin, new DocumentAccessRequest("ADMINISTRATORS", "Rajesh Admin"))
                .andExpect(status().isOk());

        // ALL_STAFF file (folder default) for the staff, not for parents
        mockMvc.perform(multipart(BASE + "/documents/folders/" + folderId + "/files")
                        .file(new MockMultipartFile("file", "Timetable.pdf", "application/pdf", "%PDF-1.4 timetable".getBytes()))
                        .header("Authorization", admin))
                .andExpect(status().isCreated());

        // a teacher cannot see or open the administrators' file
        assertThat(data(getAs("/documents", teacher, "tenantId", tenantId.toString(), "folderId", folderId)
                .andExpect(status().isOk())).size()).isEqualTo(1);
        mockMvc.perform(get(BASE + "/documents/" + minutesId + "/content").header("Authorization", teacher))
                .andExpect(status().isNotFound());
        // a parent sees neither file (the timetable is staff only)
        assertThat(data(getAs("/documents", parent, "tenantId", tenantId.toString(), "folderId", folderId)
                .andExpect(status().isOk())).size()).isZero();
        mockMvc.perform(get(BASE + "/documents/" + minutesId + "/content").header("Authorization", parent))
                .andExpect(status().isNotFound());
        // the principal sees both, and the administrators' file downloads with the safe headers
        assertThat(data(getAs("/documents", principal, "tenantId", tenantId.toString(), "folderId", folderId)
                .andExpect(status().isOk())).size()).isEqualTo(2);
        mockMvc.perform(get(BASE + "/documents/" + minutesId + "/content").header("Authorization", principal))
                .andExpect(status().isOk())
                .andExpect(content().bytes(pdf))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }
}
