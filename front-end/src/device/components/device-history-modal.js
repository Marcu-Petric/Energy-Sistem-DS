import React from 'react';
import {
    Button,
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    FormGroup,
    Label,
    Input
} from 'reactstrap';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";
import { getMeasurementsForDay } from '../../monitoring/api/measurements';

class DeviceHistoryModal extends React.Component {

    constructor(props) {
        super(props);
        this.state = {
            selectedDate: new Date().toISOString().slice(0, 10), // YYYY-MM-DD
            measurements: [],
            loading: false,
            errorStatus: 0,
            error: null
        };

        this.handleDateChange = this.handleDateChange.bind(this);
        this.loadData = this.loadData.bind(this);
    }

    componentDidUpdate(prevProps) {
        if (this.props.isOpen && !prevProps.isOpen && this.props.device) {
            // Modal just opened: reset state and load today's data
            this.setState({
                selectedDate: new Date().toISOString().slice(0, 10),
                measurements: [],
                loading: false,
                errorStatus: 0,
                error: null
            }, this.loadData);
        }
    }

    handleDateChange(event) {
        this.setState({ selectedDate: event.target.value }, this.loadData);
    }

    loadData() {
        const { device } = this.props;
        const { selectedDate } = this.state;

        if (!device || !device.serial) return;

        this.setState({ loading: true, errorStatus: 0, error: null });

        getMeasurementsForDay(device.serial, selectedDate, (result, status, err) => {
            if (result !== null && status === 200) {
                // sort by timestamp ascending just to be sure
                const sorted = [...result].sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp));
                this.setState({
                    measurements: sorted,
                    loading: false
                });
            } else {
                this.setState({
                    errorStatus: status,
                    error: err,
                    loading: false
                });
            }
        });
    }

    renderChart() {
        const { measurements } = this.state;

        if (!measurements.length) {
            return <p>No measurements for this day.</p>;
        }

        // Simple responsive line chart using SVG (no external chart lib)
        const maxValue = Math.max(...measurements.map(m => m.value || 0), 1);
        const minValue = Math.min(...measurements.map(m => m.value || 0));
        const valueRange = Math.max(maxValue - minValue, maxValue * 0.1); // avoid too flat lines

        const width = 800;
        const height = 320;
        const paddingLeft = 40;
        const paddingRight = 10;
        const paddingTop = 10;
        const paddingBottom = 30;

        const innerWidth = width - paddingLeft - paddingRight;
        const innerHeight = height - paddingTop - paddingBottom;

        const points = measurements.map((m, index) => {
            const value = m.value || 0;
            const x = paddingLeft + (measurements.length === 1 ? innerWidth / 2 : (index / (measurements.length - 1)) * innerWidth);
            const normalized = (value - minValue) / valueRange;
            const y = paddingTop + innerHeight - normalized * innerHeight;
            return { x, y, m };
        });

        const polylinePoints = points.map(p => `${p.x},${p.y}`).join(' ');

        // Y-axis ticks (kWh labels)
        const yTicks = [];
        const yTickCount = 4;
        for (let i = 0; i <= yTickCount; i++) {
            const ratio = i / yTickCount;
            const value = maxValue - ratio * (maxValue - minValue);
            const y = paddingTop + innerHeight * ratio;
            yTicks.push({ y, value });
        }

        return (
            <div style={{ overflowX: 'auto' }}>
                <svg width={width} height={height} style={{ maxWidth: '100%' }}>
                    {/* Axes */}
                    <line
                        x1={paddingLeft}
                        y1={paddingTop}
                        x2={paddingLeft}
                        y2={paddingTop + innerHeight}
                        stroke="#ccc"
                    />
                    <line
                        x1={paddingLeft}
                        y1={paddingTop + innerHeight}
                        x2={paddingLeft + innerWidth}
                        y2={paddingTop + innerHeight}
                        stroke="#ccc"
                    />

                    {/* Y-axis ticks and labels */}
                    {yTicks.map((t, idx) => (
                        <g key={`ytick-${idx}`}>
                            <line
                                x1={paddingLeft - 5}
                                y1={t.y}
                                x2={paddingLeft}
                                y2={t.y}
                                stroke="#aaa"
                            />
                            <text
                                x={paddingLeft - 8}
                                y={t.y + 3}
                                fontSize="9"
                                textAnchor="end"
                            >
                                {t.value.toFixed(2)}
                            </text>
                        </g>
                    ))}

                    {/* Y-axis unit */}
                    <text
                        x={paddingLeft - 25}
                        y={paddingTop + innerHeight / 2}
                        fontSize="9"
                        textAnchor="middle"
                        transform={`rotate(-90, ${paddingLeft - 25}, ${paddingTop + innerHeight / 2})`}
                    >
                        kWh
                    </text>

                    {/* Line */}
                    <polyline
                        fill="none"
                        stroke="#007bff"
                        strokeWidth="2"
                        points={polylinePoints}
                    />

                    {/* Points */}
                    {points.map(p => {
                        const date = new Date(p.m.timestamp);
                        const minuteLabel = date.getMinutes().toString().padStart(2, '0');
                        return (
                            <g key={p.m.id}>
                                <circle
                                    cx={p.x}
                                    cy={p.y}
                                    r={3}
                                    fill="#007bff"
                                />
                                <title>{`${date.getHours().toString().padStart(2, '0')}:${minuteLabel} – ${p.m.value} kWh`}</title>
                            </g>
                        );
                    })}

                    {/* X-axis labels */}
                    {points.map((p, index) => {
                        const date = new Date(p.m.timestamp);
                        const minuteLabel = date.getMinutes().toString().padStart(2, '0');
                        return (
                            <text
                                key={`label-${p.m.id}`}
                                x={p.x}
                                y={paddingTop + innerHeight + 15}
                                fontSize="9"
                                textAnchor="middle"
                            >
                                {minuteLabel}
                            </text>
                        );
                    })}

                </svg>
            </div>
        );
    }

    render() {
        const { isOpen, toggle, device } = this.props;
        const { selectedDate, loading, errorStatus, error } = this.state;

        if (!device) return null;

        return (
            <Modal isOpen={isOpen} toggle={toggle} size="lg">
                <ModalHeader toggle={toggle}>
                    Energy History for {device.name} ({device.serial})
                </ModalHeader>
                <ModalBody>
                    {errorStatus > 0 &&
                        <APIResponseErrorMessage
                            errorStatus={errorStatus}
                            error={error}
                        />
                    }

                    <FormGroup>
                        <Label for="historyDate">Select Day</Label>
                        <Input
                            type="date"
                            id="historyDate"
                            value={selectedDate}
                            onChange={this.handleDateChange}
                            disabled={loading}
                        />
                    </FormGroup>

                    <div style={{ marginTop: '15px' }}>
                        <p><strong>Energy consumption (kWh) per hour</strong></p>
                        {loading ? <p>Loading...</p> : this.renderChart()}
                    </div>
                </ModalBody>
                <ModalFooter>
                    <Button color="secondary" onClick={toggle} disabled={loading}>
                        Close
                    </Button>
                </ModalFooter>
            </Modal>
        );
    }
}

export default DeviceHistoryModal;


