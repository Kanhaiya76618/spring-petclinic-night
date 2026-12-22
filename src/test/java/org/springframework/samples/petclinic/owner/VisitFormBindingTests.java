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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Checks which request parameters {@link VisitController} applies to the entities.
 */
@WebMvcTest(VisitController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VisitFormBindingTests {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private OwnerRepository owners;

	@Test
	void savesSubmittedVisitWithoutChangingOwner() throws Exception {
		Owner owner = new Owner();
		owner.setLastName("Franklin");
		Pet pet = new Pet();
		owner.addPet(pet);
		pet.setId(1);
		given(this.owners.findById(1)).willReturn(owner);

		MockHttpServletRequestBuilder request = post("/owners/{ownerId}/pets/{petId}/visits/new", 1, 1);
		request.param("date", "2024-02-03");
		request.param("description", "Checkup");
		request.param("lastName", "Changed");
		mockMvc.perform(request).andExpect(status().is3xxRedirection());

		verify(this.owners).save(owner);
		assertThat(owner.getLastName()).isEqualTo("Franklin");
		assertThat(pet.getVisits()).hasSize(1);
		Visit visit = pet.getVisits().iterator().next();
		assertThat(visit.getDate()).isEqualTo(LocalDate.of(2024, 2, 3));
		assertThat(visit.getDescription()).isEqualTo("Checkup");
	}

}
