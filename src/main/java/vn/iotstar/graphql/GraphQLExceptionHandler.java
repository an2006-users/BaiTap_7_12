package vn.iotstar.graphql;

import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;

/** Trả lỗi nghiệp vụ (trùng tên, không tìm thấy, dữ liệu không hợp lệ) về client dưới dạng "errors" của GraphQL. */
@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

	@Override
	protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
		if (ex instanceof IllegalArgumentException) {
			return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST).message(ex.getMessage()).build();
		}
		if (ex instanceof ConstraintViolationException cve) {
			String msg = cve.getConstraintViolations().stream()
					.map(v -> v.getPropertyPath() + ": " + v.getMessage())
					.reduce((a, b) -> a + "; " + b).orElse("Dữ liệu không hợp lệ");
			return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST).message(msg).build();
		}
		return null;
	}
}
