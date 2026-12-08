package com.jwebmp.plugins.quickforms.annotations;

import com.jwebmp.plugins.quickforms.annotations.formtypes.WebForm;
import com.jwebmp.plugins.quickforms.annotations.formtypes.WebSelectComponent;
import com.jwebmp.plugins.quickforms.annotations.states.WebIgnore;
import com.jwebmp.plugins.quickforms.annotations.states.WebReadOnly;
import com.jwebmp.plugins.quickforms.annotations.wizard.WizardForm;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.module.ModuleDescriptor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the annotation vocabulary: module shape, retention/targets of every annotation, defaults and the way a
 * consumer reads the metadata off an annotated object.
 */
class QuickFormsAnnotationsTest
{
	@WebForm(name = "customer", classes = "p-3")
	static class Customer
	{
		@TextField(placeholder = "Full name", minLength = 2, maxLength = 40, required = true, classes = "x")
		String name;

		@NumberField(minimumValue = -5, maximumValue = 120, step = 0.5d)
		int age;

		@DecimalField(minimumValue = 0d)
		double balance;

		@DecimalField
		double untouchedDecimal;

		@SelectField(multiple = true)
		List<String> tags;

		@WebIgnore
		@TextField
		String internal;

		@WebReadOnly(classes = "ro")
		String readOnly;

		String plain;
	}

	@Test
	void moduleIsNamedExportsEveryPackageAndRequiresNothing()
	{
		Module module = TextField.class.getModule();
		assertTrue(module.isNamed(), "must be exercised as a named JPMS module");
		ModuleDescriptor descriptor = module.getDescriptor();
		assertEquals("com.jwebmp.plugins.quickforms.annotations", descriptor.name());
		assertEquals(Set.of("com.jwebmp.plugins.quickforms.annotations",
		                    "com.jwebmp.plugins.quickforms.annotations.formtypes",
		                    "com.jwebmp.plugins.quickforms.annotations.search",
		                    "com.jwebmp.plugins.quickforms.annotations.states",
		                    "com.jwebmp.plugins.quickforms.annotations.wizard"),
		             descriptor.exports()
		                       .stream()
		                       .map(ModuleDescriptor.Exports::source)
		                       .collect(Collectors.toSet()));
		Set<String> requires = descriptor.requires()
		                                 .stream()
		                                 .map(ModuleDescriptor.Requires::name)
		                                 .collect(Collectors.toSet());
		assertEquals(Set.of("java.base"), requires, "annotations are framework neutral");
	}

	private static List<Class<?>> annotationTypes() throws IOException
	{
		List<Class<?>> found = new ArrayList<>();
		try (var reader = TextField.class.getModule()
		                                 .getLayer()
		                                 .configuration()
		                                 .findModule("com.jwebmp.plugins.quickforms.annotations")
		                                 .orElseThrow()
		                                 .reference()
		                                 .open();
		     var names = reader.list())
		{
			for (String name : (Iterable<String>) names::iterator)
			{
				if (name.endsWith(".class") && !name.equals("module-info.class"))
				{
					try
					{
						Class<?> type = Class.forName(name.substring(0, name.length() - 6)
						                                  .replace('/', '.'));
						if (type.isAnnotation())
						{
							found.add(type);
						}
					}
					catch (ClassNotFoundException e)
					{
						fail(e);
					}
				}
			}
		}
		return found;
	}

	@Test
	@SuppressWarnings("unchecked")
	void everyAnnotationIsRuntimeRetainedAndTargetsFieldsOrTypes() throws Exception
	{
		List<Class<?>> types = annotationTypes();
		assertEquals(40, types.size(), () -> "annotation vocabulary changed: " + types);
		for (Class<?> type : types)
		{
			Retention retention = type.getAnnotation(Retention.class);
			assertNotNull(retention, type.getName());
			assertEquals(RetentionPolicy.RUNTIME, retention.value(), type.getName());
			Target target = type.getAnnotation(Target.class);
			assertNotNull(target, type.getName());
			Set<ElementType> targets = Set.of(target.value());
			assertTrue(targets.contains(ElementType.FIELD) || targets.contains(ElementType.TYPE), type.getName());
			// every member without a default is a mandatory one and must be documented here
			for (Method member : type.getDeclaredMethods())
			{
				if (member.getDefaultValue() == null)
				{
					assertTrue(Set.of("name", "group", "value", "eventClass", "formName", "labelField", "valueField",
					                  "columnHeader")
					              .contains(member.getName()), type.getSimpleName() + "." + member.getName());
				}
			}
		}
	}

	@Test
	void formLevelAnnotationsTargetTypesAndFieldLevelOnesTargetFields()
	{
		assertTrue(Arrays.asList(WebForm.class.getAnnotation(Target.class)
		                                      .value())
		                 .contains(ElementType.TYPE));
		assertTrue(Arrays.asList(WizardForm.class.getAnnotation(Target.class)
		                                         .value())
		                 .contains(ElementType.TYPE));
		assertTrue(Arrays.asList(WebSelectComponent.class.getAnnotation(Target.class)
		                                                 .value())
		                 .contains(ElementType.TYPE));
		assertTrue(Arrays.asList(TextField.class.getAnnotation(Target.class)
		                                        .value())
		                 .contains(ElementType.FIELD));
	}

	@Test
	void defaultsMatchTheDocumentedVocabulary() throws Exception
	{
		TextField text = Customer.class.getDeclaredField("plain")
		                               .getAnnotation(TextField.class);
		assertNull(text, "a field without the annotation has no metadata");

		TextField defaults = field("internal").getAnnotation(TextField.class);
		assertEquals("", defaults.style());
		assertEquals("", defaults.classes());
		assertEquals("", defaults.placeholder());
		assertFalse(defaults.required());
		assertTrue(defaults.showControlFeedback());
		assertEquals(AnnotationDefaults.UNSET_INT, defaults.minLength());
		assertEquals(AnnotationDefaults.UNSET_INT, defaults.maxLength());
		assertFalse(AnnotationDefaults.isSet(defaults.minLength()));

		ErrorMessages messages = Defaults.class.getDeclaredField("messages")
		                                        .getAnnotation(ErrorMessages.class);
		assertEquals("This field is required", messages.requiredMessage());
		assertFalse(messages.inline());

		SelectField select = field("tags").getAnnotation(SelectField.class);
		assertTrue(select.multiple());
		assertFalse(select.required());
	}

	static class Defaults
	{
		@ErrorMessages
		String messages;
	}

	private static java.lang.reflect.Field field(String name) throws NoSuchFieldException
	{
		return Customer.class.getDeclaredField(name);
	}

	@Test
	void explicitValuesAreReadBackIncludingBoundaryValuesThatDifferFromTheSentinel() throws Exception
	{
		TextField name = field("name").getAnnotation(TextField.class);
		assertEquals(2, name.minLength());
		assertEquals(40, name.maxLength());
		assertTrue(name.required());
		assertEquals("Full name", name.placeholder());
		assertEquals("x", name.classes());
		assertTrue(AnnotationDefaults.isSet(name.minLength()));

		NumberField age = field("age").getAnnotation(NumberField.class);
		assertEquals(-5, age.minimumValue());
		assertEquals(120, age.maximumValue());
		assertEquals(0.5d, age.step());
		assertTrue(AnnotationDefaults.isSet(age.minimumValue()));

		DecimalField balance = field("balance").getAnnotation(DecimalField.class);
		assertEquals(0d, balance.minimumValue());
		assertTrue(AnnotationDefaults.isSet(balance.minimumValue()), "an explicit zero is a real bound");
		assertFalse(AnnotationDefaults.isSet(balance.maximumValue()));

		DecimalField untouched = field("untouchedDecimal").getAnnotation(DecimalField.class);
		assertFalse(AnnotationDefaults.isSet(untouched.minimumValue()));
		assertFalse(AnnotationDefaults.isSet(untouched.maximumValue()));
	}

	@Test
	void sentinelHelpersRejectOnlyTheSentinel()
	{
		assertFalse(AnnotationDefaults.isSet(Integer.MIN_VALUE));
		assertTrue(AnnotationDefaults.isSet(Integer.MIN_VALUE + 1));
		assertTrue(AnnotationDefaults.isSet(0));
		assertFalse(AnnotationDefaults.isSet(Double.MIN_VALUE));
		assertTrue(AnnotationDefaults.isSet(-Double.MIN_VALUE));
		assertTrue(AnnotationDefaults.isSet(0d));
	}

	@Test
	void typeLevelFormMetadataIsReadAndInherited()
	{
		WebForm form = Customer.class.getAnnotation(WebForm.class);
		assertEquals("customer", form.name());
		assertEquals("p-3", form.classes());
		assertFalse(form.inline());

		class Sub extends Customer
		{
		}
		assertNotNull(Sub.class.getAnnotation(WebForm.class), "@WebForm is @Inherited by subclasses");
	}

	@Test
	void markerAnnotationsAreDiscoverableAndFieldsWithoutAnnotationsReportNone() throws Exception
	{
		assertTrue(field("internal").isAnnotationPresent(WebIgnore.class));
		assertEquals("ro", field("readOnly").getAnnotation(WebReadOnly.class)
		                                    .classes());
		Annotation[] none = field("plain").getDeclaredAnnotations();
		assertEquals(0, none.length);
	}
}
