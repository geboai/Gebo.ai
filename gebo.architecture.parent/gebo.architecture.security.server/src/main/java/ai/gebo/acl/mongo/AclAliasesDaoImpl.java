package ai.gebo.acl.mongo;

import java.util.List;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.architecture.persistence.IGMongoSequenceService;
import lombok.AllArgsConstructor;

/**
 * The write methods below qualify their transaction manager by name on purpose.
 *
 * A bare {@code @Transactional} here resolved to the only manager in the context,
 * which is the one Spring Boot's Neo4j auto-configuration registers as
 * {@code transactionManager} - so a MONGO write was opening a NEO4J session. With
 * the graph stack disabled that failed outright, and
 * {@code GeboSystemUserAclInitializer} could not allocate the ACL aliases of the
 * platform's own system identity at startup. See
 * {@code GeboMongoTransactionConfig}.
 */
@Service
@AllArgsConstructor
public class AclAliasesDaoImpl implements IAclAliasesDao, ApplicationListener<ContextRefreshedEvent> {
	private static final String ACL_ENTRY = "aclEntry";
	final AclEntryRecordRepository repository;
	final IGMongoSequenceService mongoSequenceService;

	@Override
	@Transactional("mongoTransactionManager")
	public int addAcl(GAclEntry entry) {
		long aclId = mongoSequenceService.nextSequence(ACL_ENTRY);
		AclEntryRecord record = new AclEntryRecord();
		record.setId((int) aclId);
		record.setGrant(entry.getGrant());
		record.setAclGrantedUniqueId(entry.getAclGrantedUniqueId());
		repository.insert(record);
		return record.getId();
	}

	@Override
	public GAclEntry findAcl(int alias) {
		AclEntryRecord record = repository.findById(alias).orElse(null);
		return record != null ? new GAclEntry(record.getAclGrantedUniqueId(), record.getGrant()) : null;
	}

	@Override
	public Integer findAlias(GAclEntry entry) {
		List<AclEntryRecord> found = repository.findByAclGrantedUniqueIdAndGrant(entry.getAclGrantedUniqueId(),
				entry.getGrant());
		return found.isEmpty() ? null : found.get(0).getId();
	}

	@Override
	@Transactional("mongoTransactionManager")
	public void removeAcl(int alias) {
		repository.deleteById(alias);
	}

	@Override
	public List<Integer> findAliasesByAclGrantedUniqueId(String aclGrantedUniqueId) {
		List<AclEntryRecord> entries = repository.findByAclGrantedUniqueId(aclGrantedUniqueId);
		return entries != null ? entries.stream().map(x -> x.getId()).toList() : List.of();
	}

	@Override
	public List<Integer> findAliasesByAclGrantedUniqueIdAndAclGrantType(String aclGrantedUniqueId,
			AclGrantType grantType) {
		List<AclEntryRecord> entries = repository.findByAclGrantedUniqueIdAndGrant(aclGrantedUniqueId, grantType);
		return entries != null ? entries.stream().map(x -> x.getId()).toList() : List.of();
	}

	@Override
	public List<Integer> findAliasesByAclGrantedUniqueIdIn(List<String> aclGrantedUniqueId) {
		List<AclEntryRecord> entries = repository.findByAclGrantedUniqueIdIn(aclGrantedUniqueId);
		return entries != null ? entries.stream().map(x -> x.getId()).toList() : List.of();
	}

	@Override
	public List<Integer> findAliasesByAclGrantedUniqueIdInAndAclGrantType(List<String> aclGrantedUniqueId,
			AclGrantType grantType) {
		List<AclEntryRecord> entries = repository.findByAclGrantedUniqueIdInAndGrant(aclGrantedUniqueId, grantType);
		return entries != null ? entries.stream().map(x -> x.getId()).toList() : List.of();
	}

	@Override
	public void onApplicationEvent(ContextRefreshedEvent event) {
		List<GAclEntry> presets = List.of(GAclEntry.EVERYONE_READ_ACCESS, GAclEntry.EVERYONE_WRITE_ACCESS,
				GAclEntry.EVERYONE_EXECUTE_ACCESS, GAclEntry.NONE_READ_ACCESS, GAclEntry.NONE_WRITE_ACCESS,
				GAclEntry.NONE_EXECUTE_ACCESS);
		for (GAclEntry data : presets) {
			if (findAlias(data) == null) {
				addAcl(data);
			}
		}

	}
}
