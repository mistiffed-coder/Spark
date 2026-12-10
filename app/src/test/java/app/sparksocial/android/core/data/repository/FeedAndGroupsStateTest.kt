package app.sparksocial.android.core.data.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedAndGroupsStateTest {

  @Test
  fun togglePostLikeAndSave_updatesCountsAndFlags() = runTest {
    val repo = InMemoryFeedRepository()
    val initial = repo.posts.value.first()
    val expectedDelta = if (initial.isLiked) -1 else 1

    repo.togglePostLike(initial.id)
    val afterLikeToggle = repo.posts.value.first { it.id == initial.id }
    assertNotEquals(initial.isLiked, afterLikeToggle.isLiked)
    assertEquals(initial.likeCount + expectedDelta, afterLikeToggle.likeCount)

    repo.togglePostSave(initial.id)
    val afterSaveToggle = repo.posts.value.first { it.id == initial.id }
    assertNotEquals(initial.isSaved, afterSaveToggle.isSaved)

    val beforeComments = afterSaveToggle.comments.size
    repo.addPostComment(initial.id, "   ")
    assertEquals(beforeComments, repo.posts.value.first { it.id == initial.id }.comments.size)

    repo.addPostComment(initial.id, "Clean layout!")
    val updatedComments = repo.posts.value.first { it.id == initial.id }.comments
    assertEquals(beforeComments + 1, updatedComments.size)
    assertTrue(updatedComments.last().isLocalPreview)
  }

  @Test
  fun toggleReelLikeAndSave_updatesCountsAndFlags() {
    val repo = InMemoryFeedRepository()
    val initial = repo.reels.value.first()
    val expectedDelta = if (initial.isLiked) -1 else 1

    repo.toggleReelLike(initial.id)
    val afterLike = repo.reels.value.first { it.id == initial.id }
    assertNotEquals(initial.isLiked, afterLike.isLiked)
    assertEquals(initial.likeCount + expectedDelta, afterLike.likeCount)

    repo.toggleReelSave(initial.id)
    val afterSave = repo.reels.value.first { it.id == initial.id }
    assertNotEquals(initial.isSaved, afterSave.isSaved)
  }

  @Test
  fun toggleJoinGroup_updatesMembershipAndMemberCount() {
    val repo = InMemoryGroupsRepository()
    val initial = repo.groups.value.first()
    val expectedDelta = if (initial.isJoined) -1 else 1

    repo.toggleJoin(initial.id)
    val toggled = repo.groups.value.first { it.id == initial.id }
    assertNotEquals(initial.isJoined, toggled.isJoined)
    assertEquals(initial.memberCount + expectedDelta, toggled.memberCount)

    repo.toggleJoin(initial.id)
    val reverted = repo.groups.value.first { it.id == initial.id }
    assertEquals(initial.isJoined, reverted.isJoined)
    assertEquals(initial.memberCount, reverted.memberCount)
  }
}
