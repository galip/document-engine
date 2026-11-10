package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.Command;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.DeleteCommand;
import com.galippala.documentmanagement.application.command.GetContentCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.MakeDraftCommand;
import com.galippala.documentmanagement.application.command.MoveCommand;
import com.galippala.documentmanagement.application.command.RejectCommand;
import com.galippala.documentmanagement.application.command.RenameCommand;
import com.galippala.documentmanagement.application.command.SetContentCommand;
import com.galippala.documentmanagement.application.command.SetPolicyCommand;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.node.PathResolver;
import com.galippala.documentmanagement.domain.node.PlacementRules;
import com.galippala.documentmanagement.domain.node.SubtreeInspector;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.shared.DomainException;

/**
 * The entry point of the application. It runs each command in its own unit of work and turns a failure into a
 * {@link CommandResult.Failure}, so one failed command doesn't stop the others.
 */
@SuppressWarnings("java:S6539") // The bus has to know every command and its handler; the sealed switch checks this.
public final class CommandBus {

    private final UnitOfWork unitOfWork;
    private final CreateNodeHandler createNode;
    private final ListHandler list;
    private final GetContentHandler getContent;
    private final SetContentHandler setContent;
    private final ApproveHandler approve;
    private final RejectHandler reject;
    private final MakeDraftHandler makeDraft;
    private final RenameHandler rename;
    private final SetPolicyHandler setPolicy;
    private final DeleteHandler delete;
    private final MoveHandler move;

    public CommandBus(NodeRepository repository, UnitOfWork unitOfWork, PolicyCatalog catalog) {
        this.unitOfWork = unitOfWork;
        PathResolver pathResolver = new PathResolver(repository);
        PlacementRules placementRules = new PlacementRules(repository);
        OperationGuard guard = new OperationGuard(catalog);
        NodeLookup lookup = new NodeLookup(repository);
        SubtreeInspector subtreeInspector = new SubtreeInspector(repository, guard);
        this.createNode = new CreateNodeHandler(repository, pathResolver, placementRules, guard);
        this.list = new ListHandler(repository, pathResolver);
        this.getContent = new GetContentHandler(lookup, guard);
        this.setContent = new SetContentHandler(repository, lookup, guard);
        this.approve = new ApproveHandler(repository, lookup, guard);
        this.reject = new RejectHandler(repository, lookup, guard);
        this.makeDraft = new MakeDraftHandler(repository, lookup, guard);
        this.rename = new RenameHandler(repository, lookup, placementRules, guard);
        this.setPolicy = new SetPolicyHandler(repository, lookup, guard);
        this.delete = new DeleteHandler(repository, lookup, subtreeInspector);
        this.move = new MoveHandler(repository, pathResolver, placementRules, subtreeInspector, catalog);
    }

    public CommandResult dispatch(Command command) {
        try {
            return unitOfWork.execute(() -> handle(command));
        } catch (DomainException | UseCaseException exception) {
            return new CommandResult.Failure(exception.getMessage());
        }
    }

    private CommandResult handle(Command command) {
        return switch (command) {
            case CreateNodeCommand create -> createNode.handle(create);
            case ListCommand listCommand -> list.handle(listCommand);
            case GetContentCommand getContentCommand -> getContent.handle(getContentCommand);
            case SetContentCommand setContentCommand -> setContent.handle(setContentCommand);
            case ApproveCommand approveCommand -> approve.handle(approveCommand);
            case RejectCommand rejectCommand -> reject.handle(rejectCommand);
            case MakeDraftCommand makeDraftCommand -> makeDraft.handle(makeDraftCommand);
            case RenameCommand renameCommand -> rename.handle(renameCommand);
            case SetPolicyCommand setPolicyCommand -> setPolicy.handle(setPolicyCommand);
            case DeleteCommand deleteCommand -> delete.handle(deleteCommand);
            case MoveCommand moveCommand -> move.handle(moveCommand);
        };
    }
}
