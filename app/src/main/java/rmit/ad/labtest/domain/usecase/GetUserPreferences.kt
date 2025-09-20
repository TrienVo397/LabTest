package rmit.ad.labtest.domain.usecase

import rmit.ad.labtest.domain.model.UserPreferences
import rmit.ad.labtest.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserPreferences @Inject constructor(
    private val repository: PreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> {
        return repository.getUserPreferences()
    }
}
