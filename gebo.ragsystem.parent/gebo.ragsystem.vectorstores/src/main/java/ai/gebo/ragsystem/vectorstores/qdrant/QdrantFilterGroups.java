/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ragsystem.vectorstores.qdrant;

import org.springframework.ai.vectorstore.filter.Filter.Expression;
import org.springframework.ai.vectorstore.filter.Filter.ExpressionType;
import org.springframework.ai.vectorstore.filter.Filter.Group;
import org.springframework.ai.vectorstore.filter.Filter.Operand;

/**
 * Removes the groups (the parenthesised subexpressions) Qdrant would drop from a
 * filter expression before Qdrant gets it.
 *
 * <p>
 * Spring AI's Qdrant filter converter turns a {@link Group} into an empty filter,
 * which matches every point: {@code (KNOWLEDGEBASE_CODE IN ['kb']) && ...} searched
 * every knowledge base. A group adds nothing to an expression tree, whose shape
 * already holds the precedence the parentheses gave, so the expression without
 * those groups selects the same points and Qdrant gets all of its conditions.
 * </p>
 * <p>
 * The group right under a {@code NOT} is the one the converter reads (it refuses a
 * {@code NOT} without it), so that one stays, without the groups inside it.
 * </p>
 * <p>
 * Only for Qdrant: the converters writing a query language need the groups to
 * write their parentheses.
 * </p>
 */
public final class QdrantFilterGroups {

	private QdrantFilterGroups() {
	}

	/**
	 * @return true when the expression has a group Qdrant would drop
	 */
	public static boolean hasGroups(Expression expression) {
		if (expression == null)
			return false;
		if (expression.type() == ExpressionType.NOT && expression.left() instanceof Group group)
			return hasGroups(group.content());
		return hasGroups(expression.left()) || hasGroups(expression.right());
	}

	private static boolean hasGroups(Operand operand) {
		if (operand instanceof Group)
			return true;
		if (operand instanceof Expression expression)
			return hasGroups(expression);
		return false;
	}

	/**
	 * @return the expression with every group Qdrant would drop replaced by its
	 *         content, the same instance when it has none, null for null
	 */
	public static Expression withoutGroups(Expression expression) {
		if (!hasGroups(expression))
			return expression;
		if (expression.type() == ExpressionType.NOT && expression.left() instanceof Group group)
			return new Expression(ExpressionType.NOT, new Group(withoutGroups(group.content())));
		final Operand left = withoutGroups(expression.left());
		return expression.right() == null ? new Expression(expression.type(), left)
				: new Expression(expression.type(), left, withoutGroups(expression.right()));
	}

	private static Operand withoutGroups(Operand operand) {
		if (operand instanceof Group group)
			return withoutGroups(group.content());
		if (operand instanceof Expression expression)
			return withoutGroups(expression);
		return operand;
	}
}
