/**
 * Framework neutral annotations that describe how an object is turned into a form by JWebMP QuickForms. The module
 * has no dependencies; the annotations are read reflectively by the consumer.
 */
module com.jwebmp.plugins.quickforms.annotations {
	exports com.jwebmp.plugins.quickforms.annotations;
	exports com.jwebmp.plugins.quickforms.annotations.formtypes;
	exports com.jwebmp.plugins.quickforms.annotations.search;
	exports com.jwebmp.plugins.quickforms.annotations.wizard;
	exports com.jwebmp.plugins.quickforms.annotations.states;
}
