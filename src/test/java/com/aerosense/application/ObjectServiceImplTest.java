package com.aerosense.application;

import com.aerosense.persistence.*;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.*;
import org.springframework.jms.core.JmsTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

public class ObjectServiceImplTest {

    @Mock private ObjectRepository objectRepository;
    @Mock private ObjectConverter objectConverter;

    @Mock
    private JmsTemplate jmsTemplate;

    @InjectMocks
    private ObjectSearchService objectSearchService;

    @InjectMocks
    private ObjectRelationshipService objectRelationshipService;

    private ObjectMessagePublisher objectMessagePublisher;
    private ObjectServiceImpl objectService;

    @BeforeEach
    void setUp() {
        openMocks(this);
        objectMessagePublisher = new ObjectMessagePublisher(jmsTemplate);
        objectMessagePublisher.setJmsTarget("test.object-updates");
        objectService = new ObjectServiceImpl(
                objectRepository,
                objectConverter,
                objectSearchService,
                objectRelationshipService,
                objectMessagePublisher);
        objectService.setSpringApplicationName("testApp");
    }

    @Nested
    @DisplayName("Create Object")
    class CreateObject {

        @Test
        void shouldSucceed_whenOperatorAndValidData() {
            ObjectBoundary object = new ObjectBoundary();
            object.setCreatedBy(new UserID("op@example.com", "testApp"));
            object.setAlias("alias");
            object.setType("type");
            object.setStatus("active");

            ObjectEntity entity = new ObjectEntity();
            ObjectBoundary saved = new ObjectBoundary();

            when(objectConverter.toEntity(any())).thenReturn(entity);
            when(objectRepository.save(any())).thenReturn(entity);
            when(objectConverter.toBoundary(entity)).thenReturn(saved);

            ObjectBoundary result = objectService.create(object, UserRole.OPERATOR);

            assertNotNull(result);
            verify(objectRepository).save(entity);
        }

        @Test
        void shouldThrow_whenUserIsNotOperator() {
            ObjectBoundary object = new ObjectBoundary();
            object.setCreatedBy(new UserID("user@example.com", "testApp"));

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.create(object, UserRole.END_USER));
            assertEquals("Only operators can create objects", ex.getMessage());
        }

        @Test
        void shouldThrow_whenAliasIsMissing() {
            ObjectBoundary object = new ObjectBoundary();
            object.setCreatedBy(new UserID("operator@example.com", "testApp"));
            object.setType("type");
            object.setStatus("status");

            object.setAlias("");

            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> objectService.create(object, UserRole.OPERATOR));
            assertEquals("Missing alias", ex.getMessage());
        }

        @Test
        void shouldThrow_whenTypeIsMissing() {
            ObjectBoundary object = new ObjectBoundary();
            object.setCreatedBy(new UserID("operator@example.com", "testApp"));
            object.setAlias("alias");
            object.setStatus("status");

            object.setType("");

            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> objectService.create(object, UserRole.OPERATOR));
            assertEquals("Missing type", ex.getMessage());
        }

        @Test
        void shouldThrow_whenStatusIsMissing() {
            ObjectBoundary object = new ObjectBoundary();
            object.setCreatedBy(new UserID("operator@example.com", "testApp"));
            object.setAlias("alias");
            object.setType("type");

            object.setStatus("");

            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> objectService.create(object, UserRole.OPERATOR));
            assertEquals("Missing status", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Get All Objects")
    class GetAll {

        @Test
        void shouldReturnAll_whenUserIsOperator() {
            ObjectEntity active = new ObjectEntity(); active.setActive(true);
            ObjectEntity inactive = new ObjectEntity(); inactive.setActive(false);

            when(objectRepository.findAll(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(active, inactive)));
            when(objectConverter.toBoundary(any())).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.getAll(UserRole.OPERATOR, 10, 0);

            assertEquals(2, result.size());
        }

        @Test
        void shouldThrow_whenUserIsAdmin() {
            when(objectRepository.findAll(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.getAll(UserRole.ADMIN, 10, 0));
            assertEquals("Only end users and operators can invoke this command", ex.getMessage());
        }

        @Test
        void shouldFilterInactive_whenUserIsEndUser() {
            ObjectEntity active = new ObjectEntity(); active.setActive(true);
            ObjectEntity inactive = new ObjectEntity(); inactive.setActive(false);

            when(objectRepository.findByActiveTrue(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(active)));

            when(objectConverter.toBoundary(active)).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.getAll(UserRole.END_USER, 10, 0);

            assertEquals(1, result.size());
        }
    }

    @Nested
    @DisplayName("Update Object")
    class Update {

        @Test
        void shouldThrow_whenUserNotOperator() {

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.update("123", new ObjectBoundary(), UserRole.END_USER));

            assertEquals("Only operator can modify objects", ex.getMessage());
        }

        @Test
        void shouldThrow_whenObjectNotFound() {
            when(objectRepository.findById("missing")).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> objectService.update("missing", new ObjectBoundary(), UserRole.OPERATOR));

            assertEquals("Could not find object with ID: missing", ex.getMessage());
        }

        @Test
        void shouldThrow_whenTryingToUpdateImmutableFields() {
            ObjectEntity existing = new ObjectEntity();
            when(objectRepository.findById("1")).thenReturn(Optional.of(existing));

            ObjectBoundary update = new ObjectBoundary();
            update.setObjectId(new ObjectID("some-id"));
            update.setCreatedBy(new UserID("sys", "email"));
            update.setCreationTimestamp(new Date());

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.update("1", update, UserRole.OPERATOR));

            assertEquals("Cannot update immutable fields", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Clean Up")
    class CleanUp {

        @Test
        void shouldThrow_whenNotAdmin() {
            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.cleanUp(UserRole.OPERATOR));

            assertEquals("Only admin can delete all objects", ex.getMessage());
        }

        @Test
        void shouldSucceed_whenAdmin() {
            objectService.cleanUp(UserRole.ADMIN);

            verify(objectRepository).deleteAll();
        }
    }

    @Nested
    @DisplayName("Bind and Relation Methods")
    class Relations {

        @Test
        void bindObjects_shouldSucceed_whenValid() {
            ObjectEntity parent = new ObjectEntity();
            parent.setSystemID("sys");
            parent.setObjectID("parentID");

            ObjectEntity child = new ObjectEntity();
            child.setSystemID("sys");
            child.setObjectID("childID");

            when(objectRepository.findById("parent")).thenReturn(Optional.of(parent));
            when(objectRepository.findById("child")).thenReturn(Optional.of(child));

            objectService.bindObjects("sys", "parent", "sys", "child", UserRole.OPERATOR);

            assertTrue(parent.getChildrenIDs().contains("childID"));
            assertTrue(child.getParentIDs().contains("parentID"));
            verify(objectRepository).save(parent);
            verify(objectRepository).save(child);
        }

        @Test
        void bindObjects_shouldThrow_whenParentNotFound() {
            when(objectRepository.findById("parent")).thenReturn(Optional.empty());


            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> objectService.bindObjects("sys", "parent", "sys", "child", UserRole.OPERATOR));

            assertEquals("Parent not found", ex.getMessage());
        }

        @Test
        void bindObjects_shouldThrow_whenChildNotFound() {
            ObjectEntity parent = new ObjectEntity();
            parent.setSystemID("sys");
            when(objectRepository.findById("parent")).thenReturn(Optional.of(parent));
            when(objectRepository.findById("child")).thenReturn(Optional.empty());


            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> objectService.bindObjects("sys", "parent", "sys", "child", UserRole.OPERATOR));

            assertEquals("Child not found", ex.getMessage());
        }

        @Test
        void getChildren_shouldThrow_whenParentNotFound() {
            when(objectRepository.findById("parent")).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> objectService.getChildren("sys", "parent", UserRole.OPERATOR, 5, 0));

            assertEquals("Parent not found", ex.getMessage());
        }

        @Test
        void getChildren_shouldThrow_whenChildIsMissing() {
            ObjectEntity parent = new ObjectEntity();
            parent.setSystemID("sys");
            parent.setChildrenIDs(Set.of("missing"));
            parent.setActive(true);

            when(objectRepository.findById("parent")).thenReturn(Optional.of(parent));

            when(objectRepository.findById("missing")).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                () -> objectService.getChildren("sys", "parent", UserRole.END_USER, 5, 0));

            assertEquals("Child with ID missing not found", ex.getMessage());
        }


        @Test
        void getParents_shouldThrow_whenChildNotFound() {
            when(objectRepository.findById("child")).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> objectService.getParents("sys", "child", UserRole.END_USER, 5, 0));

            assertEquals("Child not found", ex.getMessage());
        }

        @Test
        void getParents_shouldThrow_whenParentIsMissing() {
            ObjectEntity child = new ObjectEntity();
            child.setSystemID("sys");
            child.setParentIDs(Set.of("missing"));
            child.setActive(true);

            when(objectRepository.findById("child")).thenReturn(Optional.of(child));

            when(objectRepository.findById("missing")).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                () -> objectService.getParents("sys", "child", UserRole.END_USER, 5, 0));

            assertEquals("Parent with ID missing not found", ex.getMessage());
        }

    }

    @Nested
    @DisplayName("Search Methods Access Control")
    class Search {

        @Test
        void searchByAlias_shouldReturnResults_whenOperator() {
            ObjectEntity entity = new ObjectEntity();
            when(objectRepository.findByAlias(eq("alias"), any(Pageable.class)))
                    .thenReturn(List.of(entity));
            when(objectConverter.toBoundary(entity)).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.searchByAlias(UserRole.OPERATOR, "alias", 10, 0);

            assertEquals(1, result.size());
        }

        @Test
        void searchByAliasPattern_shouldReturnResults_whenEndUser() {
            ObjectEntity entity = new ObjectEntity(); entity.setActive(true);
            when(objectRepository.findByAliasContainingAndActiveTrue(eq("partial"), any(Pageable.class)))
                    .thenReturn(List.of(entity));
            when(objectConverter.toBoundary(entity)).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.searchByAliasPattern(UserRole.END_USER, "partial", 10, 0);

            assertEquals(1, result.size());
        }

        @Test
        void searchByType_shouldReturnResults_whenOperator() {
            ObjectEntity entity = new ObjectEntity();
            when(objectRepository.findByType(eq("sensor"), any(Pageable.class)))
                    .thenReturn(List.of(entity));
            when(objectConverter.toBoundary(entity)).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.searchByType("sensor", UserRole.OPERATOR, 10, 0);

            assertEquals(1, result.size());
        }

        @Test
        void searchByStatus_shouldReturnResults_whenEndUserAndActiveOnly() {
            ObjectEntity entity = new ObjectEntity(); entity.setActive(true);
            ObjectEntity inactive = new ObjectEntity(); inactive.setActive(false);
            when(objectRepository.findByStatusAndActiveTrue(eq("active"), any(Pageable.class)))
                    .thenReturn(List.of(entity));
            when(objectConverter.toBoundary(entity)).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.searchByStatus("active", UserRole.END_USER, 10, 0);

            assertEquals(1, result.size());
        }

        @Test
        void searchByTypeAndStatus_shouldReturnResults_whenOperator() {
            ObjectEntity entity = new ObjectEntity();
            when(objectRepository.findByTypeAndStatus(eq("type"), eq("status"), any(Pageable.class)))
                    .thenReturn(List.of(entity));
            when(objectConverter.toBoundary(entity)).thenReturn(new ObjectBoundary());

            List<ObjectBoundary> result = objectService.searchByTypeAndStatus("type", "status", UserRole.OPERATOR, 10, 0);

            assertEquals(1, result.size());
        }

        @Test
        void searchByAlias_shouldThrow_whenUserIsAdmin() {
            when(objectRepository.findByAlias(eq("alias"), any(Pageable.class))).thenReturn(List.of());

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.searchByAlias(UserRole.ADMIN, "alias", 10, 0));

            assertEquals("Only end users and operators can invoke this command", ex.getMessage());
        }

        @Test
        void searchByAliasPattern_shouldThrow_whenUserIsAdmin() {
            when(objectRepository.findByAliasContaining(eq("partial"), any(Pageable.class))).thenReturn(List.of());

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.searchByAliasPattern(UserRole.ADMIN, "partial", 10, 0));

            assertEquals("Only end users and operators can invoke this command", ex.getMessage());
        }

        @Test
        void searchByType_shouldThrow_whenUserIsAdmin() {
            when(objectRepository.findByType(eq("type"), any(Pageable.class))).thenReturn(List.of());

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.searchByType("type", UserRole.ADMIN, 10, 0));

            assertEquals("Only end users and operators can invoke this command", ex.getMessage());
        }

        @Test
        void searchByStatus_shouldThrow_whenUserIsAdmin() {
            when(objectRepository.findByStatus(eq("active"), any(Pageable.class))).thenReturn(List.of());

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.searchByStatus("active", UserRole.ADMIN, 10, 0));

            assertEquals("Only end users and operators can invoke this command", ex.getMessage());
        }

        @Test
        void searchByTypeAndStatus_shouldThrow_whenUserIsAdmin() {
            when(objectRepository.findByTypeAndStatus(eq("type"), eq("active"), any(Pageable.class)))
                    .thenReturn(List.of());

            UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                    () -> objectService.searchByTypeAndStatus("type", "active", UserRole.ADMIN, 10, 0));

            assertEquals("Only end users and operators can invoke this command", ex.getMessage());
        }
    }


}
