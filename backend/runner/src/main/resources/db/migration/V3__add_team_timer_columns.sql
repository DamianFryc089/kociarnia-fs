ALTER TABLE chess_game_entity
    ADD COLUMN team_time_millis bigint DEFAULT -1 NOT NULL;

ALTER TABLE chess_team_entity
    ADD COLUMN remaining_time_millis bigint DEFAULT -1 NOT NULL;

