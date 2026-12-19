package com.example.launchpad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrOkuyucuTest {
    @Test fun sunucuBicimi() {
        val s = QrOkuyucu.coz("launchpad://pair?url=http%3A%2F%2F192.168.1.25%3A8000&token=482913")
        assertEquals(QrSonuc("192.168.1.25", "8000", "482913"), s)
    }
    @Test fun kisaBicim() {
        val s = QrOkuyucu.coz("launchpad://10.0.2.2:8000?token=123456")
        assertEquals(QrSonuc("10.0.2.2", "8000", "123456"), s)
    }
    @Test fun gecersizler() {
        assertNull(QrOkuyucu.coz("https://example.com"))
        assertNull(QrOkuyucu.coz("launchpad://pair?url=http%3A%2F%2F1.2.3.4%3A8000"))
        assertNull(QrOkuyucu.coz("launchpad://10.0.2.2?token=1"))
        assertNull(QrOkuyucu.coz("launchpad://10.0.2.2:abc?token=1"))
    }
}
