package org.scraper;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.anyString;
import static org.mockito.ArgumentMatchers.any;

import org.apache.http.util.EntityUtils;
import java.awt.image.renderable.ContextualRenderedImageFactory;
import java.io.IOException;
import java.util.concurrent.Semaphore;

import org.apache.http.HttpEntity;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
class ApiPollerTest {
  @Mock
  private ApiServiceModel mockService;

  @Mock
  private DataWriter mockDataWriter;

  @Mock
  private Semaphore mockSemaphore;

  @Test
  public void testConstructor() {
    assertThrows(
        NullPointerException.class, () -> new ApiPoller(mockService, mockDataWriter, null));
    assertThrows(
        NullPointerException.class, () -> new ApiPoller(null, mockDataWriter, mockSemaphore));
    assertThrows(NullPointerException.class, () -> new ApiPoller(mockService, null, mockSemaphore));
    assertDoesNotThrow(() -> new ApiPoller(mockService, mockDataWriter, mockSemaphore));
  }

  @Test
  void testRunWithGoodApi() throws InterruptedException, IOException {
    when(mockService.getUrl()).thenReturn("https://meowfacts.herokuapp.com/");
    doNothing().when(mockDataWriter).writeData(anyString(), anyString());
    doNothing().when(mockSemaphore).acquire();
    doNothing().when(mockSemaphore).release();
    ApiPoller apiPoller = new ApiPoller(mockService, mockDataWriter,
        mockSemaphore);
    try (var httpClientMock = mock(CloseableHttpClient.class);
        MockedStatic<EntityUtils> staticEntityUtilsMock = mockStatic(EntityUtils.class);
        var httpClientBuilderMock = mockConstruction(HttpClientBuilder.class, (mock, context) -> {
          var statusLineMock = mock(StatusLine.class);
          when(statusLineMock.getStatusCode()).thenReturn(200);
          var httpResponseMock = mock(CloseableHttpResponse.class);
          var httpResponceEntityMock = mock(HttpEntity.class);
          when(httpResponseMock.getStatusLine()).thenReturn(statusLineMock);
          when(httpResponseMock.getEntity()).thenReturn(httpResponceEntityMock);

          when(httpClientMock.execute(any(HttpGet.class))).thenReturn(httpResponseMock);
          when(mock.build()).thenReturn(httpClientMock);
        });
        var httpGetMock = mockConstruction(HttpGet.class);) {
      staticEntityUtilsMock.when(() -> {
        EntityUtils.toString(any(HttpEntity.class));
      }).thenReturn("{}");
      apiPoller.run();
      verify(httpClientMock, atLeastOnce()).execute(any(HttpGet.class));
    }
    verify(mockService, atLeastOnce()).getUrl();
    verify(mockDataWriter, atLeastOnce()).writeData(anyString(), anyString());
  }
}
