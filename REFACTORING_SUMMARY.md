# Exception Handling Refactoring - Summary

This project has been refactored to follow senior-level exception handling patterns, based on the best practices outlined in the provided article. Below is a comprehensive summary of the changes.

## 📋 Applied Patterns

### ✅ Pattern 1: Validate First, Catch Never

**What Changed:**
- Removed try-catch blocks that were catching validation errors
- Validation now happens at the door using existing `@NotBlank` and `@Size` annotations
- Invalid input throws specific exceptions (`ValidationException`, `InvalidRequestException`) instead of being caught

**Example:**
```java
// ❌ BEFORE: Try-catch wrapping validation
try {
    CreateItemRequest request = new CreateItemRequest(...);
    // ... validation code
} catch (Exception e) {
    ResponseUtil.sendError(context, 400, "Invalid request data");
}

// ✅ AFTER: Validation throws specific exceptions
CreateItemRequest request = new CreateItemRequest(...);
ValidationResult validation = BeanValidator.validate(request);
if (!validation.isValid()) {
    throw new ValidationException(validation.getErrorMessage());
}
```

---

### ✅ Pattern 2: Custom Exception Hierarchy

**What Was Created:**

1. **Base Exception: `AppException`**
   - All custom exceptions extend this
   - Contains `statusCode` and `errorCode` fields
   - Location: `com.example.exception.AppException`

2. **Specific Exceptions:**
   - **`NotFoundException`** (404) - When requested resource doesn't exist
   - **`ValidationException`** (400) - When validation fails
   - **`InvalidRequestException`** (400) - When request format is wrong
   - **`DatabaseException`** (500) - When database operations fail

**Benefits:**
- Exceptions are self-explanatory
- Each exception knows its HTTP status code
- No more catching generic `Exception`
- Clear error codes for API consumers

**Example:**
```java
// ❌ BEFORE: Generic error handling
repository.findById(id)
    .onSuccess(item -> {
        if (item == null) {
            ResponseUtil.sendError(context, 404, "Item not found");
        }
    });

// ✅ AFTER: Specific exception with context
repository.findById(id)
    .onSuccess(item -> {
        if (item == null) {
            throw new NotFoundException("Item", id);
            // Message: "Item not found with id: 123"
        }
    });
```

---

### ✅ Pattern 3: Centralized Error Handling

**What Was Created:**

**`GlobalErrorHandler`** - Single place for all error handling
- Registered in `ApiRouter` for status codes 400, 404, 500
- Automatically catches all custom `AppException` types
- Extracts status code and error code from exceptions
- Returns consistent error response format

**Router Configuration:**
```java
// Register global error handler - catches all exceptions
router.errorHandler(400, GlobalErrorHandler::handle);
router.errorHandler(404, GlobalErrorHandler::handle);
router.errorHandler(500, GlobalErrorHandler::handle);
```

**Error Response Format:**
```json
{
  "error": true,
  "errorCode": "NOT_FOUND",
  "message": "Item not found with id: 123",
  "status": 404
}
```

**Benefits:**
- Zero duplication across controllers
- Single source of truth for error formatting
- Easy to modify error response structure globally
- Unexpected errors are logged and returned safely

**Example:**
```java
// ❌ BEFORE: Error handling in every method
public void getItemById(RoutingContext context) {
    repository.findById(id)
        .onSuccess(item -> {
            if (item == null) {
                ResponseUtil.sendError(context, 404, "Item not found");
                return;
            }
            ResponseUtil.sendJsonResponse(context, 200, item);
        })
        .onFailure(err -> ResponseUtil.sendError(context, 500, "Failed to fetch item"));
}

// ✅ AFTER: Clean handler, errors handled globally
public void getItemById(RoutingContext context) {
    repository.findById(id)
        .onSuccess(item -> {
            if (item == null) {
                throw new NotFoundException("Item", id);
            }
            ResponseUtil.sendJsonResponse(context, 200, item);
        })
        .onFailure(context::fail);  // Passes to GlobalErrorHandler
}
```

---

### ✅ Pattern 4: Result Objects for Expected Failures

**What Was Created:**

**`Result<T>` class** - For handling expected failures without exceptions
- Location: `com.example.result.Result`
- Methods: `ok()`, `failure()`, `map()`, `flatMap()`, etc.
- Functional programming style for clean error handling

**When to Use:**
- Use `Result<T>` when failure is **expected** (e.g., "user not found")
- Use exceptions when failure is **exceptional** (e.g., database connection lost)

**Example Usage:**
```java
// Instead of throwing NotFoundException for expected scenario:
public Result<JsonObject> findUser(int id) {
    return repository.findById(id)
        .map(Result::ok)
        .orElse(Result.failure("User not found with id: " + id));
}

// Caller handles it cleanly:
Result<JsonObject> result = service.findUser(123);
if (result.isSuccess()) {
    return ResponseEntity.ok(result.getValue());
} else {
    return ResponseEntity.notFound().build();
}
```

**Note:** The current implementation uses exceptions for "not found" scenarios, but the `Result` class is available for future use cases where you want to avoid exceptions for expected outcomes.

---

## 🔄 What Changed in Each Layer

### **ItemHandler** (Controllers)
- ❌ Removed: All try-catch blocks
- ✅ Added: Specific exception throwing (`ValidationException`, `NotFoundException`, etc.)
- ✅ Changed: `.onFailure(context::fail)` to pass errors to global handler
- **Result:** Clean, readable handlers without error handling clutter

### **ItemRepositoryImpl** (Data Access)
- ❌ Removed: Generic error passing
- ✅ Added: `DatabaseException` wrapping for all database errors
- **Result:** Database errors are now identifiable and properly categorized

### **ApiRouter** (Routing)
- ✅ Added: Global error handler registration
- **Result:** Centralized error handling for entire API

### **New Exception Package**
- ✅ Created: `com.example.exception` package
- ✅ Contains: 5 exception classes with specific purposes

### **New Result Package**
- ✅ Created: `com.example.result` package
- ✅ Contains: `Result<T>` class for functional error handling

---

## 📊 Before vs After Comparison

### Code Reduction
- **ItemHandler.java**: Reduced from ~150 lines to ~130 lines
- **Try-catch blocks**: Reduced from 2 to 1 (only for DTO parsing)
- **Error handling duplication**: Eliminated completely

### Error Clarity
| Before | After |
|--------|-------|
| Generic "Failed to fetch item" | Specific "Item not found with id: 123" |
| Generic 500 errors | Proper status codes (404, 400, 500) |
| No error codes | Clear error codes (NOT_FOUND, VALIDATION_FAILED, etc.) |

---

## 🚀 How to Use the New Patterns

### 1. Throwing Exceptions
```java
// For validation errors
if (!validation.isValid()) {
    throw new ValidationException(validation.getErrorMessage());
}

// For not found
if (item == null) {
    throw new NotFoundException("Item", id);
}

// For invalid requests
if (body == null) {
    throw new InvalidRequestException("Request body is required");
}

// For database errors
try {
    // database operation
} catch (SQLException e) {
    throw new DatabaseException("operation description", e);
}
```

### 2. In Async Handlers
```java
repository.findById(id)
    .onSuccess(item -> {
        // Throw exceptions as needed
        if (item == null) {
            throw new NotFoundException("Item", id);
        }
        // Process success case
    })
    .onFailure(context::fail);  // Pass to global handler
```

### 3. Using Result (Optional Pattern)
```java
// For expected failures you don't want to throw exceptions for
public Result<JsonObject> findOptionalItem(int id) {
    JsonObject item = repository.findById(id);
    if (item == null) {
        return Result.failure("Not found");
    }
    return Result.ok(item);
}

// Calling code
Result<JsonObject> result = service.findOptionalItem(123);
result.ifSuccess(item -> sendResponse(item))
      .ifFailure(error -> sendNotFound());
```

---

## 🎯 Key Takeaways

1. **Validate at the door** - Don't catch validation errors, prevent them
2. **Throw specific exceptions** - Every exception tells a story
3. **Handle errors once** - Global handler eliminates duplication
4. **Reserve try-catch for the unexpected** - Use it sparingly
5. **Expected != Exceptional** - Use Result for normal failure cases

---

## 🛠️ Next Steps (Optional Enhancements)

1. **Add more specific exceptions** as needed (e.g., `DuplicateItemException`)
2. **Use Result pattern** for operations where failure is a normal flow (e.g., search)
3. **Add logging** to GlobalErrorHandler for production monitoring
4. **Add error tracing** (correlation IDs) for debugging
5. **Document error codes** in API documentation

---

## 📚 Reference

This refactoring follows the patterns from:
**"Junior Devs Use Try-Catch Everywhere. Senior Devs Use These 4 Exception Handling Patterns"**

All patterns have been adapted for Vert.x (instead of Spring Boot) while maintaining the core principles.
