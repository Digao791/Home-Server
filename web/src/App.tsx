import {
    Routes,
    Route,
    Navigate
} from 'react-router-dom';

import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { ApplicationsPage } from './pages/ApplicationsPage';
import { ProtectedRoute } from './components/ProtectedRoute';
import { FilesPage } from './pages/FilesPage';
import { MainLayout } from './layouts/MainLayout';
import { PhotosPage } from './pages/PhotosPage';
import { VideosPage } from './pages/VideosPage';
import DockerPage from './pages/DockerPage';

function PlaceholderPage({ title }: { title: string }) {

    return (
        <div>
            <h1>{title}</h1>
            <p>Coming soon.</p>
        </div>
    );
}

export default function App() {

    return (
        <Routes>

            <Route
                path="/login"
                element={<LoginPage />}
            />

            <Route element={<ProtectedRoute />}>

                <Route element={<MainLayout />}>

                    <Route
                        index
                        element={<DashboardPage />}
                    />

                    <Route
                        path="applications"
                        element={<ApplicationsPage />}
                    />

                    <Route
                        path="files"
                        element={<FilesPage />}
                    />

                    <Route
                        path="photos"
                        element={<PhotosPage />}
                    />

                    <Route
                        path="videos"
                        element={<VideosPage />}
                    />

                    <Route
                        path="docker"
                        element={<DockerPage />}
                    />

                    <Route
                        path="settings"
                        element={<PlaceholderPage title="Settings" />}
                    />

                </Route>

            </Route>

            <Route
                path="*"
                element={<Navigate to="/" replace />}
            />

        </Routes>
    );
}