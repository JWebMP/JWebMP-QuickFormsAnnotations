package com.jwebmp.plugins.quickforms.annotations;

/**
 * Sentinel values used as the "not specified" default of the numeric members of the field annotations. Java
 * annotation members cannot be {@code null}, so a member that still holds one of these values was left unset by the
 * developer and must not be rendered as a constraint.
 *
 * @author GedMarc
 */
public final class AnnotationDefaults
{
	/**
	 * Default of every unset {@code int} member (lengths, integer bounds)
	 */
	public static final int UNSET_INT = Integer.MIN_VALUE;

	/**
	 * Default of every unset {@code double} member (decimal bounds). Note that this is {@link Double#MIN_VALUE}, the
	 * smallest positive value, kept for source compatibility with the original annotations.
	 */
	public static final double UNSET_DOUBLE = Double.MIN_VALUE;

	private AnnotationDefaults()
	{
	}

	/**
	 * @param value an {@code int} annotation member
	 * @return true when the member was set to something other than the default
	 */
	public static boolean isSet(int value)
	{
		return value != UNSET_INT;
	}

	/**
	 * @param value a {@code double} annotation member
	 * @return true when the member was set to something other than the default
	 */
	public static boolean isSet(double value)
	{
		return Double.compare(value, UNSET_DOUBLE) != 0;
	}
}
