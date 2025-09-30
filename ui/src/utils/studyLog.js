export function getOrCreateParticipantId() {
    const KEY = 'participantId';
    let id = localStorage.getItem(KEY);
    if (!id) {
        id = (crypto?.randomUUID?.() || Math.random().toString(36).slice(2));
        localStorage.setItem(KEY, id);
    }
    return id;
}
export function getSessionId() {
    const KEY = 'sessionId';
    let id = sessionStorage.getItem(KEY);
    if (!id) {
        id = (crypto?.randomUUID?.() || Math.random().toString(36).slice(2));
        sessionStorage.setItem(KEY, id);
    }
    return id;
}
export function getOrCreateTaskId() {
    const KEY = 'currentTaskId';
    let id = localStorage.getItem(KEY);
    if (!id) {
        id = (crypto?.randomUUID?.() || Math.random().toString(36).slice(2));
        localStorage.setItem(KEY, id);
    }
    return id;
}
export function setCurrentId(id) {
    if (id) sessionStorage.setItem('currentId', id);
}
/*
export function logStudyEvent({ action, target, taskId, metadata = {} }) {
    const payload = {
        participantId: getOrCreateParticipantId(),
        sessionId: getSessionId(),
        // taskId: taskId ?? sessionStorage.getItem('currentTaskId') ?? null,
        taskId: taskId ?? getOrCreateTaskId() ?? null,
        action, target,
        studyVersion: 'v1',
        appVersion: '0.1',
        timestamp: new Date().toISOString(),
        metadata
    };
    fetch('http://localhost:8080/study/log', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    }).catch(() => {});
}
*/

export async function logStudyEvent({ action, target, taskId, metadata = {} }) {
    const payload = {
        participantId: getOrCreateParticipantId(),
        sessionId: getSessionId(),
        taskId: taskId ?? sessionStorage.getItem('currentTaskId') ?? crypto.randomUUID(),
        action, target,
        studyVersion: 'v1',
        appVersion: '0.1',
        timestamp: new Date().toISOString(),
        metadata
    };

    try {
        const res = await fetch('http://localhost:8080/study/log', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        sessionStorage.setItem('currentId', data.id);
        return data;
    } catch {
        return null;
    }
}



export function logStudyCompletedEvent(id) {
    if (!id) return;
    console.log("TaskId3232: " + {id});
    fetch(`http://localhost:8080/study/log/${id}/update`, {
        method: 'PUT'
    }).catch(() => {});
// taskId = 'eef364e6-b273-4327-9634-81a70c696328';
}