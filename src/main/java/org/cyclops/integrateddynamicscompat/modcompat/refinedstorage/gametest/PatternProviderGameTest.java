package org.cyclops.integrateddynamicscompat.modcompat.refinedstorage.gametest;

import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.status.TaskStatus;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkDetails;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkId;
import com.refinedmods.refinedstorage.api.autocrafting.task.Task;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskId;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.autocrafting.ParentContainer;
import com.refinedmods.refinedstorage.api.network.autocrafting.PatternProvider;
import com.refinedmods.refinedstorage.api.network.node.NetworkNode;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Provides a single pattern to an RS network, using only the public RS API.
 * Tasks are tracked but never stepped, so they remain visible until the end of the test.
 */
class PatternProviderGameTest implements NetworkNode, PatternProvider {

    private final ExternalPatternSinkId id = ExternalPatternSinkId.create();
    private final List<ParentContainer> parents = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();
    private final Pattern pattern;
    @Nullable
    private Network network;

    PatternProviderGameTest(Pattern pattern) {
        this.pattern = pattern;
    }

    @Nullable
    @Override
    public Network getNetwork() {
        return network;
    }

    @Override
    public void setNetwork(@Nullable Network network) {
        this.network = network;
    }

    @Override
    public void onAddedIntoContainer(ParentContainer parentContainer) {
        parents.add(parentContainer);
        parentContainer.add(this, pattern, 0);
    }

    @Override
    public void onRemovedFromContainer(ParentContainer parentContainer) {
        parents.remove(parentContainer);
        parentContainer.remove(this, pattern);
    }

    @Override
    public void addTask(Task task) {
        tasks.add(task);
        parents.forEach(parent -> parent.taskAdded(this, task));
    }

    @Override
    public void cancelTask(TaskId taskId) {
        tasks.stream().filter(task -> task.getId().equals(taskId)).forEach(Task::cancel);
    }

    @Override
    public List<TaskStatus> getTaskStatuses() {
        return tasks.stream().map(Task::getStatus).toList();
    }

    @Override
    public long getAmount(ResourceKey resource) {
        return tasks.stream()
                .filter(task -> task.getResource().equals(resource))
                .mapToLong(Task::getAmount)
                .sum();
    }

    @Override
    public void receivedExternalIteration() {

    }

    @Override
    public Result insertAll(Pattern pattern, Collection<ResourceAmount> resources, Action action) {
        return Result.SKIPPED;
    }

    @Override
    public ExternalPatternSinkId getId() {
        return id;
    }

    @Nullable
    @Override
    public ExternalPatternSinkDetails getDetails() {
        return null;
    }

}
