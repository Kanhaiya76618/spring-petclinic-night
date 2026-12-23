/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Verifies that the owner creation endpoint does not bind request parameters directly
 * onto nested persistent state of the {@link Owner} entity (mass assignment, see Sonar
 * rule java:S4684).
 */
@WebMvcTest(OwnerController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerControllerMassAssignmentTests {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private OwnerRepository owners;

	@Test
	void creationFormDoesNotBindNestedPetsFromRequest() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/new");
		request.param("firstName", "Joe");
		request.param("lastName", "Bloggs");
		request.param("address", "123 Caramel Street");
		request.param("city", "London");
		request.param("telephone", "1316761638");
		request.param("pets[0].name", "InjectedPet");
		mockMvc.perform(request);

		ArgumentCaptor<Owner> captor = ArgumentCaptor.forClass(Owner.class);
		verify(this.owners, atMost(1)).save(captor.capture());
		for (Owner saved : captor.getAllValues()) {
			assertThat(saved.getPets()).as("pets must not be mass-assigned from request parameters").isEmpty();
		}
	}

}
