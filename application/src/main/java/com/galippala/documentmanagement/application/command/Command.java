package com.galippala.documentmanagement.application.command;

/**
 * A request from the outside world. Each command has one handler.
 */
public sealed interface Command
        permits CreateNodeCommand,
                ListCommand,
                GetContentCommand,
                SetContentCommand,
                ApproveCommand,
                RejectCommand,
                MakeDraftCommand,
                RenameCommand,
                SetPolicyCommand,
                DeleteCommand,
                MoveCommand {}
