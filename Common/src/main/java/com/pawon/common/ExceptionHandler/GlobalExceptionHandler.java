//package com.pawon.common.ExceptionHandler;
//
//import com.pawon.common.Exception.*;
//import com.pawon.common.domain.Result;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import java.util.Objects;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    /**
//     * 处理自定义业务异常
//     */
//    @ExceptionHandler(AuthorizationException.class)
//    public ResponseEntity<Result<String>> handleAuthorizationException(AuthorizationException e) {
//        Result<String> result = Result.error(401, e.getMessage());
//        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
//    }
//
//    @ExceptionHandler(AddOperationException.class)
//    public ResponseEntity<Result<String>> handleAddOperationException(AddOperationException e) {
//        Result<String> result = Result.error(500, e.getMessage());
//        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @ExceptionHandler(DeleteOperationException.class)
//    public ResponseEntity<Result<String>> handleDeleteOperationException(DeleteOperationException e) {
//        Result<String> result = Result.error(500, e.getMessage());
//        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @ExceptionHandler(UpdateOperationException.class)
//    public ResponseEntity<Result<String>> handleUpdateOperationException(UpdateOperationException e) {
//        Result<String> result = Result.error(500, e.getMessage());
//        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @ExceptionHandler(QueryOperationException.class)
//    public ResponseEntity<Result<String>> handleQueryOperationException(QueryOperationException e) {
//        Result<String> result = Result.error(500, e.getMessage());
//        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<Result<String>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
//        Result<String> result = Result.error(400, Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage());
//        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
//    }
//
//    /**
//     * 处理运行时异常
//     */
//    @ExceptionHandler(RuntimeException.class)
//    public ResponseEntity<Result<String>> handleRuntimeException(RuntimeException e) {
//        // 生产环境可记录日志，此处返回通用错误信息
//        Result<String> result = Result.error(500, "服务器内部错误");
//        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    /**
//     * 处理其他未捕获的异常
//     */
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<Result<String>> handleException(Exception e) {
//        Result<String> result = Result.error(500, "服务器内部错误");
//        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//}