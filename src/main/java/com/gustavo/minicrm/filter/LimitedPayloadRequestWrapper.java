package com.gustavo.minicrm.filter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.IOException;

public class LimitedPayloadRequestWrapper extends HttpServletRequestWrapper {

    private final long maxBytes;

    public LimitedPayloadRequestWrapper(HttpServletRequest request, long maxBytes) {
        super(request);
        this.maxBytes = maxBytes;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        ServletInputStream originalStream = super.getInputStream();
        return new ServletInputStream() {
            private long bytesRead = 0;

            @Override
            public boolean isFinished() {
                return originalStream.isFinished();
            }

            @Override
            public boolean isReady() {
                return originalStream.isReady();
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                originalStream.setReadListener(readListener);
            }

            @Override
            public int read() throws IOException {
                int b = originalStream.read();
                if (b != -1) {
                    bytesRead++;
                    if (bytesRead > maxBytes) {
                        throw new PayloadTooLargeException();
                    }
                }
                return b;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                int read = originalStream.read(b, off, len);
                if (read != -1) {
                    bytesRead += read;
                    if (bytesRead > maxBytes) {
                        throw new PayloadTooLargeException();
                    }
                }
                return read;
            }
        };
    }
}
