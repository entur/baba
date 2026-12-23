-- Role assignments are resolved by matching the e-mail address returned by the permission store
-- against the user's contact details: an e-mail address must identify exactly one user.
-- E-mail addresses and usernames are stored in lower case by the application.

ALTER TABLE contact_details
    ADD CONSTRAINT contact_details_unique_email UNIQUE (email);

ALTER TABLE user_account
    ADD CONSTRAINT user_account_unique_username UNIQUE (username);
