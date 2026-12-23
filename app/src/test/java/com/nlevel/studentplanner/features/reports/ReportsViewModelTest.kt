import com.nlevel.studentplanner.core.database.TaskDao
import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.reports.presentation.ReportsViewModel
import com.nlevel.studentplanner.features.tasks.data.TaskRemoteDataSource
import com.nlevel.studentplanner.features.tasks.data.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class FakeTaskDao(private val tasks: List<TaskEntity>) : TaskDao {
    override fun observeTasks(userId: String): Flow<List<TaskEntity>> = flowOf(tasks)
    override suspend fun getPendingSyncTasks(userId: String): List<TaskEntity> = emptyList()
    override suspend fun getTask(taskId: String, userId: String): TaskEntity? = tasks.find { it.id == taskId }
    override suspend fun insertTask(task: TaskEntity) {}
    override suspend fun insertTasks(tasks: List<TaskEntity>) {}
    override suspend fun updateTask(task: TaskEntity): Int = 1
    override suspend fun markTaskAsSynced(taskId: String, userId: String, updatedAt: Long) {}
    override suspend fun markTaskAsDeleted(taskId: String, userId: String, updatedAt: Long) {}
    override suspend fun updateTaskCompletion(taskId: String, userId: String, isCompleted: Boolean, updatedAt: Long): Int = 1
    override suspend fun setTaskCompletion(taskId: String, userId: String, isCompleted: Boolean, updatedAt: Long): Int = 1
}

class FakeTaskRepository(private val taskDao: TaskDao) : TaskRepository(
    taskDao = taskDao
) {
    override fun observeTasks(): Flow<List<TaskEntity>> {
        return taskDao.observeTasks("user123")
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun reportCalculations_correctlyGroupsTasksAndCalculatesPercentages() = runTest {
        val today = LocalDate.now().toString()
        val mockTasks = listOf(
            TaskEntity(
                id = "1",
                userId = "user123",
                title = "Study Task 1",
                description = "",
                category = "Study",
                date = today,
                startTime = "09:00",
                endTime = "10:00",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isCompleted = true
            ),
            TaskEntity(
                id = "2",
                userId = "user123",
                title = "Study Task 2",
                description = "",
                category = "Study",
                date = today,
                startTime = "10:00",
                endTime = "11:00",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isCompleted = false
            ),
            TaskEntity(
                id = "3",
                userId = "user123",
                title = "Skill Task 1",
                description = "",
                category = "Skill",
                date = today,
                startTime = "12:00",
                endTime = "13:00",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isCompleted = true
            )
        )

        val fakeDao = FakeTaskDao(mockTasks)
        val fakeRepo = FakeTaskRepository(fakeDao)
        val viewModel = ReportsViewModel(fakeRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.totalTasks)
        assertEquals(2, state.completedTasks)
        assertEquals(1, state.pendingTasks)
        assertEquals(0, state.overdueTasks)
        assertEquals(66, state.completionPercentage)
        assertEquals(2, state.categoryReports.size)
    }
}
