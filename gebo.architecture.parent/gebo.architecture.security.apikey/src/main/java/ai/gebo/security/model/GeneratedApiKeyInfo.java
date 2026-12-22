package ai.gebo.security.model;

import java.util.Date;

import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;
@Data

@EntityDescription(description = "The information of a generated API key: its expiration and the user it acts as")
public class GeneratedApiKeyInfo extends GBaseObject {

	@NotNull
	private Date expiration = null;
	@NotNull
	private String impersonatedUser = null;
}
