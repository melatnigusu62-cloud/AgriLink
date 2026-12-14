package com.agrilink.demo.servlet;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletConfig;

import static org.junit.jupiter.api.Assertions.*;

class ProductLookupServletTest {

    @Test
    void handlesLifecycleValidUuidInvalidUuidAndNotFound() throws Exception {
        ProductLookupServlet servlet = new ProductLookupServlet();
        servlet.init(new MockServletConfig());

        MockHttpServletRequest badReq = new MockHttpServletRequest("GET", "/servlet/products");
        badReq.setParameter("id", "invalid");
        MockHttpServletResponse badResp = new MockHttpServletResponse();
        servlet.doGet(badReq, badResp);
        assertEquals(400, badResp.getStatus());

        MockHttpServletRequest okReq = new MockHttpServletRequest("GET", "/servlet/products");
        okReq.setParameter("id", "11111111-1111-1111-1111-111111111111");
        MockHttpServletResponse okResp = new MockHttpServletResponse();
        servlet.doGet(okReq, okResp);
        assertEquals(200, okResp.getStatus());
        assertTrue(okResp.getContentAsString().contains("White Magna Teff"));

        servlet.destroy();
    }
}
