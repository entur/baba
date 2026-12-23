/*
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by
 * the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 *   https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and
 * limitations under the Licence.
 *
 */

package no.rutebanken.baba.organisation.rest.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.NestedRuntimeException;
import org.springframework.dao.DataIntegrityViolationException;

@Provider
public class SpringExceptionMapper
  extends ExceptionMapperBase
  implements ExceptionMapper<NestedRuntimeException> {

  private static final Logger LOGGER = LoggerFactory.getLogger(SpringExceptionMapper.class);

  @Override
  public Response toResponse(NestedRuntimeException e) {
    LOGGER.debug("Operation failed with exception: {}", e.getMessage(), e);
    if (e instanceof DataIntegrityViolationException) {
      // The root cause is a database error: its message exposes the SQL statement.
      return Response
        .status(Response.Status.CONFLICT)
        .type(MediaType.TEXT_PLAIN)
        .entity(conflictMessage(e))
        .build();
    }
    Throwable t = e;
    if (e.getRootCause() != null) {
      t = e.getRootCause();
    }

    return super.buildResponse(t);
  }

  private static String conflictMessage(NestedRuntimeException e) {
    String message = String.valueOf(e.getMessage()).toLowerCase(Locale.ROOT);
    if (message.contains("contact_details_unique_email")) {
      return "A user with this email address already exists";
    }
    if (message.contains("user_account_unique_username")) {
      return "A user with this username already exists";
    }
    return "The request conflicts with existing data";
  }
}
