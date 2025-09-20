package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.UserPreferences
import rmit.ad.labtest.domain.repository.PreferencesRepository
import javax.inject.Inject

class UpdateUserPreferences @Inject constructor(
    private val repository: PreferencesRepository
) {
    suspend operator fun invoke(preferences: UserPreferences) {
        repository.updateUserPreferences(preferences)
    }
}
