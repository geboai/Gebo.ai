package ai.gebo.atlassian.confluence.search.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;

@Data
@JsonClassDescription("Filters on Confluence content attributes (CQL fields)")
public class ConfluenceContentAttributeFilter {
    @JsonClassDescription("Group of keywords search matching policy")
    public enum TextMatchMode { ANY, ALL }
    @JsonPropertyDescription("List of Confluence space keys to search in (CQL: space)")
    private List<String> spaceKeys = null;
    @JsonPropertyDescription("List of Confluence content types among page, blogpost, attachment and comment, null for the pages, the blog posts and the attachments (CQL: type)")
    private List<String> contentTypes = null;
    @JsonPropertyDescription("List of Confluence content IDs (numeric) (CQL: id)")
    private List<Long> contentIds = null;
    @JsonPropertyDescription("List of terms/phrases to search in the title (CQL: title ~ \"term\")")
    private List<String> titleTerms = null;
    private TextMatchMode titleTermsMatchMode = null;
    @JsonPropertyDescription("List of terms/phrases to search in the content body (CQL: text ~ \"term\")")
    private List<String> textTerms = null;
    private TextMatchMode textTermsMatchMode = null;
    @JsonPropertyDescription("List of terms/phrases to search in the comments of the pages: what was discussed, answered or decided about them (CQL: type = comment AND text ~ \"term\")")
    private List<String> commentTerms = null;
    private TextMatchMode commentTermsMatchMode = null;
    @JsonPropertyDescription("List of labels (CQL: label)")
    private List<String> labels = null;
    private TextMatchMode labelsMatchMode = null;
    @JsonPropertyDescription("List of ancestor content IDs (pages under a page tree) (CQL: ancestor)")
    private List<Long> ancestorIds = null;
    @JsonPropertyDescription("Contents created from this day on, yyyy-MM-dd (CQL: created)")
    private String createdFrom = null;
    @JsonPropertyDescription("Contents created up to this day included, yyyy-MM-dd (CQL: created)")
    private String createdTo = null;
    @JsonPropertyDescription("Contents last modified from this day on, yyyy-MM-dd (CQL: lastmodified)")
    private String updatedFrom = null;
    @JsonPropertyDescription("Contents last modified up to this day included, yyyy-MM-dd (CQL: lastmodified)")
    private String updatedTo = null;
}