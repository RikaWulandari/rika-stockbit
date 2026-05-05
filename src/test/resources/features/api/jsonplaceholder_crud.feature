@api
Feature: JSONPlaceholder API — Posts CRUD Validation

  Background:
    Given the base URI points to the JSONPlaceholder API

  # -------------------------------------------------------
  #  Scenario 3 — Create a new post
  # -------------------------------------------------------
  @api @post-create
  Scenario: Create a post and verify the persisted data
    When I submit a POST to "/posts" with:
      | title  | Learn API Testing                           |
      | body   | Practicing API testing with JSONPlaceholder |
      | userId | 101                                         |
    Then the HTTP status code should be 201
    And the response field "title" should equal "Learn API Testing"
    And the response field "body" should equal "Practicing API testing with JSONPlaceholder"
    And the response field "userId" should equal 101
    And the response field "id" should not be null
    And the response should validate against schema "post_schema.json"

  # -------------------------------------------------------
  #  Scenario 4 — Retrieve all posts
  # -------------------------------------------------------
  @api @post-retrieve
  Scenario: Retrieve all posts and verify each entry has an id
    When I submit a GET to "/posts"
    Then the HTTP status code should be 200
    And every item in the response array should have a non-null "id" field
    And the response should validate against schema "posts_array_schema.json"

  # -------------------------------------------------------
  #  Scenario 5 — Delete a post
  # -------------------------------------------------------
  @api @post-delete
  Scenario: Delete post 1 and confirm the server acknowledges it
    When I submit a DELETE to "/posts/1"
    Then the HTTP status code should be 200
    And the response body should be an empty JSON object
    And the response should validate against schema "delete_schema.json"

  # -------------------------------------------------------
  #  Scenario 6 — Update a post
  # -------------------------------------------------------
  @api @post-update
  Scenario: Update post 1 and confirm the updated values are returned
    When I submit a PUT to "/posts/1" with:
      | title  | Updated Post Title                |
      | body   | This is the updated body content. |
      | userId | 99                                |
    Then the HTTP status code should be 200
    And the response field "title" should equal "Updated Post Title"
    And the response field "body" should equal "This is the updated body content."
    And the response field "userId" should equal 99
    And the response field "id" should not be null
    And the response should validate against schema "post_schema.json"
