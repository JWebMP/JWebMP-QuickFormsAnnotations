/*
 * Copyright (C) 2017 GedMarc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jwebmp.plugins.quickforms.annotations;

import java.lang.annotation.*;

/**
 *
 * Use with @WebSelectComponent on the collection object to specify label and value from the inside object
 *
 * @author GedMarc
 * @since 25 Mar 2017
 */
@Target({ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface SelectField
{
	boolean multiple() default false;

	String style() default "";

	String classes() default "";

	boolean required() default false;

	boolean showControlFeedback() default true;

	String regex() default "";

	String regexBind() default "";
}
