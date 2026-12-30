package com.separ.roster;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RosterEntryRepository extends JpaRepository<RosterEntry, Long> {

    @Query(value = """
            select exists (
                select 1
                from roster_identities identity
                join roster_entries re
                  on re.id = identity.roster_entry_id
                 and re.assignment_id = identity.assignment_id
                where re.assignment_id = :assignmentId
            )
            """, nativeQuery = true)
    boolean hasLinkedStudents(@Param("assignmentId") Long assignmentId);

    @Modifying
    @Query("delete from RosterEntry roster where roster.assignment.id = :assignmentId")
    int deleteAllByAssignmentId(@Param("assignmentId") Long assignmentId);
}
