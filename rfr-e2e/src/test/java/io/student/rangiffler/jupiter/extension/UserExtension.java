package io.student.rangiffler.jupiter.extension;

import io.student.rangiffler.data.UserFixture;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.lang.reflect.Parameter;
import java.util.stream.IntStream;

import static io.student.rangiffler.utils.RandomDataUtils.randomPassword;
import static io.student.rangiffler.utils.RandomDataUtils.randomUsername;

public final class UserExtension implements BeforeEachCallback, ParameterResolver {

  private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UserExtension.class);

  @Override
  public void beforeEach(ExtensionContext context) {
    Parameter[] parameters = context.getRequiredTestMethod().getParameters();
    IntStream.range(0, parameters.length)
        .filter(index -> parameters[index].isAnnotationPresent(User.class))
        .forEach(index -> {
          UserFixture fixture = new UserFixture(new TestUser(randomUsername(), randomPassword()));
          context.getStore(NAMESPACE).put(index, fixture);
          fixture.create();
        });
  }

  @Override
  public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
    return parameterContext.getParameter().getType() == TestUser.class
        && parameterContext.isAnnotated(User.class)
        && extensionContext.getTestMethod().filter(parameterContext.getDeclaringExecutable()::equals).isPresent();
  }

  @Override
  public TestUser resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
    UserFixture fixture = extensionContext.getStore(NAMESPACE).get(parameterContext.getIndex(), UserFixture.class);
    if (fixture == null) {
      throw new ParameterResolutionException(String.format(
          "No user was created for parameter %d of %s", parameterContext.getIndex(), extensionContext.getRequiredTestMethod()));
    }
    return fixture.user();
  }
}
