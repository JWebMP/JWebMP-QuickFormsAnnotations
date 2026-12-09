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
package com.jwebmp.plugins.quickforms.annotations.search;

import java.lang.annotation.*;

/**
 * Marker to cover an input field with a given mask
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface Mask
{
	/**
	 * A character to use if a mask string is not specified
	 *
	 * @return
	 */
	char maskCharacter() default '*';

	/**
	 * Number of characters to use or any negative number to use the length of the value
	 *
	 * @return
	 */
	int maskCharacters() default -1;

	/**
	 * An empty string to use the character settings or a fixed mask
	 *
	 * @return
	 */
	String maskString() default "";
}
