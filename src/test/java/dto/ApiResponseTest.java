package dto;

import org.junit.jupiter.api.Test;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test for API response DTOs
 */
public class ApiResponseTest {

    @Test
    public void testApiResponseSuccess() {
        String testData = "test data";
        ApiResponse<String> response = ApiResponse.success(testData);

        assertTrue(response.isSuccess());
        assertEquals(testData, response.getData());
        assertEquals("Success", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void testApiResponseSuccessWithMessage() {
        String testData = "test data";
        String message = "Custom success message";
        ApiResponse<String> response = ApiResponse.success(testData, message);

        assertTrue(response.isSuccess());
        assertEquals(testData, response.getData());
        assertEquals(message, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void testApiResponseError() {
        String errorMessage = "Something went wrong";
        ApiResponse<String> response = ApiResponse.error(errorMessage);

        assertFalse(response.isSuccess());
        assertNull(response.getData());
        assertEquals(errorMessage, response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void testErrorResponse() {
        String code = "VALIDATION_ERROR";
        String message = "Invalid input";
        String path = "/api/test";

        ErrorResponse errorResponse = ErrorResponse.of(code, message, path);

        assertEquals(code, errorResponse.getCode());
        assertEquals(message, errorResponse.getMessage());
        assertEquals(path, errorResponse.getPath());
        assertNotNull(errorResponse.getTimestamp());
    }

    @Test
    public void testErrorResponseWithDetails() {
        ErrorResponse.ErrorDetail detail1 = new ErrorResponse.ErrorDetail("email", "Invalid format");
        ErrorResponse.ErrorDetail detail2 = new ErrorResponse.ErrorDetail("password", "Too short");

        ErrorResponse errorResponse = ErrorResponse.validation(
                "Validation failed",
                Arrays.asList(detail1, detail2),
                "/api/auth/register");

        assertEquals("VALIDATION_ERROR", errorResponse.getCode());
        assertEquals("Validation failed", errorResponse.getMessage());
        assertEquals("/api/auth/register", errorResponse.getPath());
        assertEquals(2, errorResponse.getDetails().size());
        assertEquals("email", errorResponse.getDetails().get(0).getField());
        assertEquals("Invalid format", errorResponse.getDetails().get(0).getMessage());
    }

    @Test
    public void testPagedResponse() {
        String[] items = { "item1", "item2", "item3" };
        PagedResponse<String> pagedResponse = PagedResponse.of(Arrays.asList(items), 0, 10, 23);

        assertEquals(3, pagedResponse.getContent().size());
        assertEquals("item1", pagedResponse.getContent().get(0));

        PagedResponse.PageMetadata page = pagedResponse.getPage();
        assertEquals(0, page.getNumber());
        assertEquals(10, page.getSize());
        assertEquals(23, page.getTotalElements());
        assertEquals(3, page.getTotalPages()); // 23 elements / 10 per page = 3 pages (rounded up)
        assertTrue(page.isFirst());
        assertFalse(page.isLast());
        assertEquals(10, page.getNumberOfElements()); // First page has 10 elements
    }
}