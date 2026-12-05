package ai.gebo.acl;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/**
 * What a stored ACL decodes to (see {@link IGAclCodec#toEntries(List)}): the
 * entries its alias numbers stand for, and the numbers that stand for nothing
 * any more because their record was removed.
 */
@Data
public class AclDecoding implements Serializable {
	/** The entries found, in the order of the alias numbers. */
	private List<GAclEntry> entries = new ArrayList<>();
	/** The alias numbers no record answers to. */
	private List<Integer> unresolvedAliases = new ArrayList<>();
}
