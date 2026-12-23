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
import org.springframework.ui.ModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Checks that {@link PetController#processUpdateForm} compares pet ids by value.
 */
class PetControllerBoxedIdComparisonTests {

	private static final int LARGE_PET_ID = 100_000;

	@Test
	void updatingPetWithLargeIdIsNotRejectedAsDuplicateOfItself() {
		PetController controller = new PetController(mock(OwnerRepository.class));

		Owner owner = new Owner();
		Pet existingPet = new Pet();
		existingPet.setName("Leo");
		owner.addPet(existingPet);
		existingPet.setId(Integer.valueOf(LARGE_PET_ID));

		Pet submittedPet = new Pet();
		submittedPet.setName("Leo");
		submittedPet.setId(Integer.valueOf(LARGE_PET_ID));

		assertThat(submittedPet.getId()).isNotSameAs(existingPet.getId());

		BindingResult result = new BeanPropertyBindingResult(submittedPet, "pet");
		String view = controller.processUpdateForm(submittedPet, result, owner, new ModelMap(),
				new RedirectAttributesModelMap());

		assertThat(result.hasFieldErrors("name")).isFalse();
		assertThat(view).isEqualTo("redirect:/owners/{ownerId}");
	}

}
