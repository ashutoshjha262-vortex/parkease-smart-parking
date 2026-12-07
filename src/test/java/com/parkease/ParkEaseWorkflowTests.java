package com.parkease;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ParkEaseWorkflowTests {
    @Autowired MockMvc mvc;

    @Test void guestPublicInfoWorks() throws Exception {
        mvc.perform(get("/api/public/info")).andExpect(status().isOk());
    }
    @Test void vehicleLoginWorksAcrossDevices() throws Exception {
        mvc.perform(post("/api/auth/vehicle").contentType(MediaType.APPLICATION_JSON).content("{\"registrationNumber\":\"MH12AB1234\",\"password\":\"1234\"}")).andExpect(status().isOk());
    }
    @Test void adminLoginWorks() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"admin@parkease.demo\",\"password\":\"admin123\"}")).andExpect(status().isOk());
    }
    @Test void adminVehicleViewRequiresAdminHeader() throws Exception {
        mvc.perform(get("/api/admin/vehicles").header("X-User-Id","1")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/vehicles").header("X-User-Id","2")).andExpect(status().isForbidden());
    }
}
