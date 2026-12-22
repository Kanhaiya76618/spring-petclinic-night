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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Checks which request parameters {@link VisitController} applies to the entities.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class VisitFormBindingTests {

	@Autowired
	private OwnerRepository owners;

	@Test
	void savesSubmittedVisitWithoutChangingOwner() throws Exception {
		MockMvcBuilders.standaloneSetup(new VisitController(this.owners))
			.build()
			.perform(post("/owners/1/pets/1/visits/new").param("date", "2024-02-03")
				.param("description", "Checkup")
				.param("lastName", "Changed"))
			.andExpect(status().is3xxRedirection());

		Owner owner = this.owners.findById(1);
		assertThat(owner.getLastName()).isEqualTo("Franklin");
		assertThat(owner.getPet(1).getVisits()).singleElement().satisfies(visit -> {
			assertThat(visit.getId()).isNotNull();
			assertThat(visit.getDate()).isEqualTo(LocalDate.of(2024, 2, 3));
			assertThat(visit.getDescription()).isEqualTo("Checkup");
		});
	}

}
