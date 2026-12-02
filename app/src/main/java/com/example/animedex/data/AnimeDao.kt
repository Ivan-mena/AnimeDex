package com.example.animedex.data

import androidx.room.*
import com.example.animedex.AnimeEntity
import com.example.animedex.AnimeGenreCrossRef
import com.example.animedex.GenreEntity
import kotlinx.coroutines.flow.Flow

data class StudioStats(
    val name: String,
    val count: Int
)

data class CharacterWithVoice(
    val name: String?,
    val imageUrl: String?,
    val role: String,
    val voiceActor: String?
)

data class AnimeWithGenres(
    @Embedded val anime: AnimeEntity,
    @Relation(
        parentColumn = "anime_id",
        entityColumn = "genre_id",
        associateBy = Junction(
            value = AnimeGenreCrossRef::class,
            parentColumn = "anime_id",
            entityColumn = "genre_id"
        )
    )
    val genres: List<GenreEntity>
)

@Dao
interface AnimeDao {
    @Query("SELECT * FROM anime ORDER BY rank LIMIT :limit")
    fun topAnime(limit: Int): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE anime_id = :id")
    fun byId(id: Int): Flow<AnimeEntity?>

    @Transaction
    @Query("SELECT * FROM anime WHERE anime_id = :id")
    fun detail(id: Int): Flow<AnimeWithGenres?>

    @Query("""
        SELECT * FROM anime
        WHERE title LIKE '%' || :text || '%' AND score >= :minScore
        ORDER BY
          CASE WHEN :sort = 'SCORE' THEN score END DESC,
          CASE WHEN :sort = 'POPULARITY' THEN popularity END ASC,
          rank ASC
    """)
    fun searchWithFilters(text: String, minScore: Float, sort: String): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE anime_id IN (:ids) ORDER BY title ASC")
    fun getFavorites(ids: List<Int>): Flow<List<AnimeEntity>>

    @Query("""
        SELECT c.name, c.image_url AS imageUrl, ac.role, p.name AS voiceActor
        FROM anime_character ac
        INNER JOIN character c ON ac.character_id = c.character_id
        LEFT JOIN character_voice_actor cva ON c.character_id = cva.character_id AND cva.language = 'Japanese'
        LEFT JOIN person p ON cva.person_id = p.person_id
        WHERE ac.anime_id = :animeId
        ORDER BY CASE WHEN ac.role = 'Main' THEN 0 ELSE 1 END, c.name ASC
    """)
    fun getCharactersForAnime(animeId: Int): Flow<List<CharacterWithVoice>>

    @Query("""
        SELECT c.name FROM company c 
        INNER JOIN anime_company ac ON c.company_id = ac.company_id 
        WHERE ac.anime_id = :animeId AND ac.role = 'Studio' LIMIT 1
    """)
    fun getStudioForAnime(animeId: Int): Flow<String?>

    @Query("SELECT * FROM anime WHERE title LIKE '%' || :text || '%' ORDER BY rank")
    fun search(text: String): Flow<List<AnimeEntity>>

    @Query("SELECT a.* FROM anime a INNER JOIN anime_genre ag ON a.anime_id = ag.anime_id INNER JOIN genre g ON ag.genre_id = g.genre_id WHERE g.name = :genre")
    fun byGenre(genre: String): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE score >= :score")
    fun minScore(score: Float): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE type = :type")
    fun byType(type: String): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE episodes IS NULL")
    fun missingEpisodes(): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime ORDER BY members DESC LIMIT 3")
    fun top3ByMembers(): Flow<List<AnimeEntity>>

    @Query("SELECT c.name, COUNT(ac.anime_id) as count FROM company c INNER JOIN anime_company ac ON c.company_id = ac.company_id WHERE ac.role = 'Studio' GROUP BY c.company_id ORDER BY count DESC LIMIT 1")
    fun topStudio(): Flow<StudioStats>
}